package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.gdal.gdal.Dataset;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class _4x1000Producer {

    private static final Integer PRODUCE_AMOUNT = 255;
    private static final Double H = 500000.0;
    private static final Double ANGLE_START = 0.0;
    private static final Double ANGLE_END = 45.0;
    private static final Double ANGLE_STEP = 0.1;
    private static final Double RESOLUTION_MULTIPLE = 1.0;

    private static final Integer HALF_WIDTH = 521952;
    private static final Integer FINAL_WIDTH = 4096;
    private static final Integer FINAL_HEIGHT = 4096;

    private static final String GRAY_RESULT_PREFIX = "gray_";
    private static final String ALIGN_RESULT_PREFIX = "align_";
    private static final String ALIGN_RESULT_NAME = "align.tif";
    private static final String LEFT_CUT_PREFIX = "left_cut_";
    private static final String RIGHT_CUT_PREFIX = "right_cut_";
    private static final String LEFT_RESAMPLE_PREFIX = "left_resample_";
    private static final String RIGHT_RESAMPLE_PREFIX = "right_resample_";
    private static final String RESULT_NAME = "result.tif";
    private static final String EVENLY_CUT_RESULT_PREFIX = "result_";
    private static final String RESULT_PREFIX = "result";

    public static void main(String[] args) {
        try {
            String txtPath = "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\red-east\\tif.txt";

            for (int i = 0; i < 32; i++) {
                String dstDirPath = "D:\\Result\\4x1000\\" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + "\\";
                new File(dstDirPath).mkdirs();
                produce(GdalUtils.getPaths(txtPath, PRODUCE_AMOUNT, 4), dstDirPath);
                deleteTemp("D:\\Result\\4x1000\\");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void produce(String[] srcPaths, String dstDirPath) throws IOException {
        Date date0 = new Date();

        gray(srcPaths, dstDirPath, 16);
        System.err.println("gray finished");

        alignFormatedTifs(dstDirPath, dstDirPath, 16);
        System.err.println("align finished");

        GdalUtils.CalcResolutionResult calcResolutionResult = GdalUtils.calcResolution(ANGLE_START, ANGLE_END, ANGLE_STEP, H);

        String alignResultPath = dstDirPath + ALIGN_RESULT_NAME;
        leftCut(alignResultPath, dstDirPath, calcResolutionResult, 16);
        System.err.println("left cut finished");

        rightCut(alignResultPath, dstDirPath, calcResolutionResult, 16);
        System.err.println("right cut finished");

        resample(dstDirPath, dstDirPath, calcResolutionResult);
        System.err.println("resample finished");

        mergeAll(dstDirPath, dstDirPath);
        System.err.println("merge all finished");

        String resultPath = dstDirPath + RESULT_NAME;
        cutEvenly(resultPath, dstDirPath, FINAL_WIDTH, 16);
        System.err.println("cut evenly finished");

        Date date1 = new Date();
        System.err.println(String.format("all finished: %d s", (date1.getTime() - date0.getTime()) / 1000));
    }

    /**
     * 取单波段
     */
    public static void gray(String[] srcPaths, String dstDirPath, Integer nThreads) throws IOException {
        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(PRODUCE_AMOUNT);

        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            String srcPath = srcPaths[i];
            String copyResultPath = dstDirPath + GRAY_RESULT_PREFIX + i + ".tif";

            executorService.submit(() -> {
                GdalUtils.gray(srcPath, copyResultPath, 1);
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
    public static void alignFormatedTifs(String srcDirPath, String dstDirPath, Integer nThreads) {
        String[] formatedTifPaths = new String[PRODUCE_AMOUNT];
        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            formatedTifPaths[i] = srcDirPath + GRAY_RESULT_PREFIX + i + ".tif";
        }
        String alignResultPath = dstDirPath + ALIGN_RESULT_NAME;

        Dataset[] srcDatasets = GdalUtils.buildDatasets(formatedTifPaths);
        double[] holderGeoTransform = new double[]{0, 0.00001, 0, 0, 0, -0.00001};

        String dstParentPath = FilenameUtils.getFullPath(alignResultPath);
        String[] srcTempPaths = new String[formatedTifPaths.length];

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(srcDatasets.length);

        for (int i = 0; i < srcDatasets.length; i++) {
            String srcTempPath = dstParentPath + ALIGN_RESULT_PREFIX + i + ".tif";

            double[] geoTransform = Arrays.copyOf(holderGeoTransform, holderGeoTransform.length);

            Dataset srcDataset = srcDatasets[i];
            holderGeoTransform[0] = holderGeoTransform[0] + srcDataset.getRasterXSize() * holderGeoTransform[1];
            srcTempPaths[i] = srcTempPath;

            executorService.submit(() -> {
                Dataset srcTempDataset = srcDataset.GetDriver().CreateCopy(srcTempPath, srcDataset, 1);
                srcTempDataset.SetGeoTransform(geoTransform);
                srcTempDataset.FlushCache();
                countDownLatch.countDown();
            });
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        GdalUtils.virtualMerge(srcTempPaths, alignResultPath);
    }

    /**
     * 将左侧图像细分切割
     */
    public static void leftCut(String srcPath, String dstDirPath, GdalUtils.CalcResolutionResult calcResolutionResult, Integer nThreads) {
        int angleDivide = (int) ((ANGLE_END - ANGLE_START) / ANGLE_STEP);

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(angleDivide);

        int xOffset = 0;
        for (int i = angleDivide - 1; i >= 0; i--) {
            String leftCutResultPath = dstDirPath + LEFT_CUT_PREFIX + i + ".tif";

            int finalXOffset = xOffset;
            int finalI = i;

            executorService.submit(() -> {
                GdalUtils.cut(srcPath, leftCutResultPath, finalXOffset, 0, calcResolutionResult.getDxs().get(finalI), FINAL_HEIGHT);
                countDownLatch.countDown();
            });

            xOffset += calcResolutionResult.getDxs().get(finalI);
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 将右侧图像细分切割
     */
    public static void rightCut(String srcPath, String dstDirPath, GdalUtils.CalcResolutionResult calcResolutionResult, Integer nThreads) {
        int angleDivide = (int) ((ANGLE_END - ANGLE_START) / ANGLE_STEP);

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(angleDivide);

        int xOffset = HALF_WIDTH;
        for (int i = 0; i < angleDivide; i++) {
            String leftCutResultPath = dstDirPath + RIGHT_CUT_PREFIX + i + ".tif";

            int finalXOffset = xOffset;
            int finalI = i;
            executorService.submit(() -> {
                GdalUtils.cut(srcPath, leftCutResultPath, finalXOffset, 0, calcResolutionResult.getDxs().get(finalI), FINAL_HEIGHT);
                countDownLatch.countDown();
            });

            xOffset += calcResolutionResult.getDxs().get(finalI);
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 通过计算的数据进行重采样
     */
    public static void resample(String srcDirPath, String dstDirPath, GdalUtils.CalcResolutionResult calcResolutionResult) {
        int angleDivide = (int) ((ANGLE_END - ANGLE_START) / ANGLE_STEP);

        for (int i = 0; i < angleDivide; i++) {
            String leftCutSrcPath = srcDirPath + LEFT_CUT_PREFIX + i + ".tif";
            String leftResampleResultPath = dstDirPath + LEFT_RESAMPLE_PREFIX + i + ".tif";
            Dataset leftSrcDataset = GdalUtils.buildDatasets(leftCutSrcPath)[0];
            double[] leftGeoTransform = leftSrcDataset.GetGeoTransform();
            double leftXReso = leftGeoTransform[1] * calcResolutionResult.getXs().get(i) * RESOLUTION_MULTIPLE;
            double leftYReso = leftGeoTransform[5] * calcResolutionResult.getYs().get(i) * RESOLUTION_MULTIPLE;
            GdalUtils.virtualResample(leftCutSrcPath, leftResampleResultPath, leftXReso, leftYReso);

            String rightCutSrcPath = srcDirPath + RIGHT_CUT_PREFIX + i + ".tif";
            String rightResampleResultPath = dstDirPath + RIGHT_RESAMPLE_PREFIX + i + ".tif";
            Dataset rightSrcDataset = GdalUtils.buildDatasets(rightCutSrcPath)[0];
            double[] rightGeoTransform = rightSrcDataset.GetGeoTransform();
            double rightXReso = rightGeoTransform[1] * calcResolutionResult.getXs().get(i) * RESOLUTION_MULTIPLE;
            double rightYReso = rightGeoTransform[5] * calcResolutionResult.getYs().get(i) * RESOLUTION_MULTIPLE;
            GdalUtils.virtualResample(rightCutSrcPath, rightResampleResultPath, rightXReso, rightYReso);
        }
    }

    /**
     * 把所有的结果拼在一起
     */
    public static void mergeAll(String srcDirPath, String dstDirPath) {
        int angleDivide = (int) ((ANGLE_END - ANGLE_START) / ANGLE_STEP);

        String[] resampleSrcPaths = new String[angleDivide * 2];

        for (int i = 0; i < angleDivide; i++) {
            resampleSrcPaths[i] = srcDirPath + LEFT_RESAMPLE_PREFIX + (angleDivide - i - 1) + ".tif";
            resampleSrcPaths[angleDivide + i] = srcDirPath + RIGHT_RESAMPLE_PREFIX + i + ".tif";
        }
        String resultPath = dstDirPath + RESULT_NAME;

        GdalUtils.merge(resampleSrcPaths, resultPath, 16);
    }

    /**
     * 横向均匀地切割（从中心算）
     */
    public static void cutEvenly(String srcPath, String dstDirPath, Integer width, Integer nThreads) {
        Dataset srcDataset = GdalUtils.buildDatasets(srcPath)[0];
        int amount = srcDataset.GetRasterXSize() / width;
        int xPreOffset = (srcDataset.GetRasterXSize() % width) / 2;

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(amount);

        for (int i = 0; i < amount; i++) {
            String resultPath = dstDirPath + EVENLY_CUT_RESULT_PREFIX + i + ".tif";
            int xOffset = xPreOffset + i * width;
            int yOffset = (srcDataset.GetRasterYSize() - FINAL_HEIGHT) / 2;
            executorService.submit(() -> {
                GdalUtils.cut(srcPath, resultPath, xOffset, yOffset, width, FINAL_HEIGHT);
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
