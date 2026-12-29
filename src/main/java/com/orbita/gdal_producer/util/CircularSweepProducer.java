package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;
import org.gdal.gdal.Dataset;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CircularSweepProducer {

    private static final Integer PRODUCE_AMOUNT = 200;
    private static final Integer ALIGN_HORIZONTAL_AMOUNT = 50;
    private static final Double RESOLUTION_MULTIPLE = 3.5;
    private static final Double H = 485000.0;

    private static final Double ANGLE_START = 25.0;
    private static final Double ANGLE_END = 45.0;
    private static final Double ANGLE_STEP = 0.1;
    private static final Integer FINAL_CUT_WIDTH = 5120;
    private static final Integer FINAL_CUT_HEIGHT = 5120;

    private static final String GRAY_RESULT_PREFIX = "gray_";
    private static final String ALIGN_RESULT_PREFIX = "align_";
    private static final String ALIGN_RESULT_NAME = "align.tif";
    private static final String CUT_RESULT_PREFIX = "cut_";
    private static final String RESAMPLE_RESULT_PREFIX = "resample_";
    private static final String MERGE_ALL_NAME = "merge.tif";
    private static final String RESULT_PREFIX = "result";
    private static final String FINAL_CUT_PREFIX = "result_";

    public static void main(String[] args) {
//        deleteTemp("D:\\Result\\CircularSweep\\");
        try {
            String txtPath = "D:\\Data\\red-east\\tif.txt";
            String srcDirPath = "D:\\Data\\red-east\\boat";
            for (int i = 0; i < 2; i++) {
                String dstDirPath = "D:\\Data\\red-east\\boat_circular_sweep\\" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + "\\";
                new File(dstDirPath).mkdirs();
                produce(GdalUtils.getPaths(txtPath, PRODUCE_AMOUNT, 999), dstDirPath);
//                deleteTemp("D:\\Data\\test");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void produce(String[] srcPaths, String dstDirPath) throws IOException {
        Date date0 = new Date();

        System.err.println("start produce");

        gray(srcPaths, dstDirPath, 16);
        System.err.println("gray finished");

        alignTifs(dstDirPath, dstDirPath);
        System.err.println("align finished");

        GdalUtils.CalcResolutionResult calcResolutionResult = GdalUtils.calcResolution(ANGLE_START, ANGLE_END, ANGLE_STEP, H);

        String alignResultPath = dstDirPath + ALIGN_RESULT_NAME;
        int cutCount = cut(alignResultPath, dstDirPath, calcResolutionResult, 16);
        System.err.println("cut finished");

        resample(dstDirPath, dstDirPath, calcResolutionResult, cutCount);
        System.err.println("resample finished");

        mergeAll(dstDirPath, dstDirPath, cutCount, 20);
        System.err.println("merge all finished");

        String resultPath = dstDirPath + MERGE_ALL_NAME;
        finalCut(resultPath, dstDirPath, 10, 5);
        System.err.println("final cut finished");

        Date date1 = new Date();
        System.err.println(String.format("all finished: %d s", (date1.getTime() - date0.getTime()) / 1000));
    }

    /**
     * 复制单波段
     */
    public static void gray(String[] srcPaths, String dstDirPath, Integer nThreads) {
        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(PRODUCE_AMOUNT);

        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            String srcPath = srcPaths[i];
            String grayResultPath = dstDirPath + GRAY_RESULT_PREFIX + i + ".tif";

            executorService.submit(() -> {
                GdalUtils.gray(srcPath, grayResultPath, 1);
                countDownLatch.countDown();
            });
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 排列合并格式化之后的图像
     */
    public static void alignTifs(String srcDirPath, String dstDirPath) {
        String[] formatedTifPaths = new String[PRODUCE_AMOUNT];
        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            formatedTifPaths[i] = srcDirPath + GRAY_RESULT_PREFIX + i + ".tif";
        }

        Dataset[] srcDatasets = GdalUtils.buildDatasets(formatedTifPaths);
        double ulX = 0;
        double ulY = 0;

        String[] srcTempPaths = new String[formatedTifPaths.length];

        double minY = Double.MAX_VALUE;
        for (int i = 0; i < srcDatasets.length; i++) {
            String srcTempPath = dstDirPath + ALIGN_RESULT_PREFIX + i + ".tif";
            Dataset srcDataset = srcDatasets[i];
            Dataset srcTempDataset = srcDataset.GetDriver().CreateCopy(srcTempPath, srcDataset, 1);

            double[] geoTransform = new double[]{ulX, 0.00001, 0, ulY, 0, -0.00001};

            srcTempDataset.SetGeoTransform(geoTransform);
            srcTempDataset.FlushCache();

            if (minY > srcDataset.GetRasterYSize() * -geoTransform[5]) {
                minY = srcDataset.GetRasterYSize() * -geoTransform[5];
            }
            ulX += srcDataset.GetRasterXSize() * geoTransform[1];
            if ((i + 1) % ALIGN_HORIZONTAL_AMOUNT == 0) {
                ulX = 0;
                ulY -= minY;
                minY = Double.MAX_VALUE;
            }

            srcTempPaths[i] = srcTempPath;
        }

        String alignResultPath = dstDirPath + ALIGN_RESULT_NAME;
        GdalUtils.virtualMerge(srcTempPaths, alignResultPath);
    }

    /**
     * 不均等切割
     */
    public static Integer cut(String srcPath, String dstDirPath, GdalUtils.CalcResolutionResult calcResolutionResult, Integer nThreads) {
        int angleDivide = (int) ((ANGLE_END - ANGLE_START) / ANGLE_STEP);

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(angleDivide);

        Dataset srcDataset = GdalUtils.buildDatasets(srcPath)[0];
        int srcWidth = srcDataset.GetRasterXSize();
        int srcHeight = srcDataset.GetRasterYSize();

        int count = 0;
        int xOffset = 0;
        for (int i = 0; i < angleDivide; i++) {
            if (xOffset + calcResolutionResult.getDxs().get(i) < srcWidth) {
                String leftCutResultPath = dstDirPath + CUT_RESULT_PREFIX + i + ".tif";

                int finalXOffset = xOffset;
                int finalI = i;
                executorService.submit(() -> {
                    GdalUtils.cut(srcPath, leftCutResultPath, finalXOffset, 0, calcResolutionResult.getDxs().get(finalI), srcHeight);
                    countDownLatch.countDown();
                });

                if (i < angleDivide - 1) {
                    xOffset += calcResolutionResult.getDxs().get(i);
                }

                count++;
            } else {
                countDownLatch.countDown();
            }
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        return count;
    }

    /**
     * 通过计算的数据进行重采样
     */
    public static void resample(String srcDirPath, String dstDirPath, GdalUtils.CalcResolutionResult calcResolutionResult, Integer cutCount) {
        CountDownLatch countDownLatch = new CountDownLatch(cutCount);

        for (int i = 0; i < cutCount; i++) {
            String cutSrcPath = srcDirPath + CUT_RESULT_PREFIX + i + ".tif";
            String resampleResultPath = dstDirPath + RESAMPLE_RESULT_PREFIX + i + ".tif";
            Dataset srcDataset = GdalUtils.buildDatasets(cutSrcPath)[0];
            double[] geoTransform = srcDataset.GetGeoTransform();
            double xReso = geoTransform[1] * calcResolutionResult.getXs().get(i) * RESOLUTION_MULTIPLE;
            double yReso = geoTransform[5] * calcResolutionResult.getYs().get(i) * RESOLUTION_MULTIPLE;

            GdalUtils.virtualResample(cutSrcPath, resampleResultPath, xReso, yReso);
            countDownLatch.countDown();
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 把所有的结果拼在一起
     */
    public static void mergeAll(String srcDirPath, String dstDirPath, Integer cutCount, Integer nThreads) {
        String[] resampleSrcPaths = new String[cutCount];

        for (int i = 0; i < cutCount; i++) {
            resampleSrcPaths[i] = srcDirPath + RESAMPLE_RESULT_PREFIX + i + ".tif";
        }
        String resultPath = dstDirPath + MERGE_ALL_NAME;

        GdalUtils.merge(resampleSrcPaths, resultPath, nThreads);
    }

    /**
     * 最后按照结果进行切割
     */
    public static void finalCut(String srcPath, String dstDirPath, Integer num, Integer nThreads) {
        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(nThreads);

        for (int i = 0; i < num; i++) {
            String cutResultPath = dstDirPath + FINAL_CUT_PREFIX + i + ".tif";

            int finalI = i;
            executorService.submit(() -> {
                GdalUtils.cut(srcPath, cutResultPath, FINAL_CUT_WIDTH * finalI, 0, FINAL_CUT_WIDTH, FINAL_CUT_HEIGHT);
                countDownLatch.countDown();
            });

        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void deleteTemp(String dirPath) {
        System.gc();
        Collection<File> files = FileUtils.listFiles(new File(dirPath), new String[]{"tif", "vrt"}, true);
        for (File file : files) {
            if (!file.getName().startsWith(RESULT_PREFIX) || !file.getAbsolutePath().endsWith("tif")) {
                file.delete();
            }
        }
    }

}
