package com.orbita.gdal_producer.util;

import org.gdal.gdal.Dataset;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PushSweepProducer {

    private static final Integer PRODUCE_AMOUNT = 32;
    private static final Integer ALIGN_HORIZONTAL_AMOUNT = 8;
    private static final Double RESOLUTION_MULTIPLE = 3.5;
    private static final Integer FINAL_CUT_WIDTH = 5120;
    private static final Integer FINAL_CUT_HEIGHT = 5120;

    private static final String GRAY_RESULT_PREFIX = "gray_";
    private static final String ALIGN_RESULT_PREFIX = "align_";
    private static final String ALIGN_RESULT_NAME = "align.tif";
    private static final String RESAMPLE_RESULT_NAME = "resample.tif";
    private static final String RESULT_NAME = "result.tif";
    private static final String FINAL_CUT_PREFIX = "result_";

    public static void main(String[] args) {

        try {
            String txtPath = "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\red-east\\tif.txt";
            String srcDirPath = "\\\\192.168.1.24\\weixindashuju_gongxiang\\临时共享盘\\red-east\\";
            for (int i = 0; i < 1; i++) {
//        String dstDirPath = "D:\\Result\\PushSweep\\" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + "\\";
                String dstDirPath = "D:\\Result\\PushSweep\\test\\";
                new File(dstDirPath).mkdirs();
                produce(GdalUtils.getPaths(txtPath, PRODUCE_AMOUNT, 999), dstDirPath);
                deleteTemp("D:\\Result\\PushSweep\\");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void produce(String[] srcPaths, String dstDirPath) throws IOException {
        Date date0 = new Date();

        gray(srcPaths, dstDirPath, 16);
        System.err.println("format finished");

        alignTifs(dstDirPath, dstDirPath);
        System.err.println("align finished");

        String alignResultPath = dstDirPath + ALIGN_RESULT_NAME;
        resample(alignResultPath, dstDirPath);
        System.err.println("resample finished");

        String resultPath = dstDirPath + RESAMPLE_RESULT_NAME;
        finalCut(resultPath, dstDirPath, 2, 2);
        System.err.println("final cut finished");

        Date date1 = new Date();
        System.err.println(String.format("all finished: %d s", (date1.getTime() - date0.getTime()) / 1000));
    }

    /**
     * 获取单波段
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
     * 通过计算的数据进行重采样
     */
    public static void resample(String srcPath, String dstDirPath) {
        Dataset srcDataset = GdalUtils.buildDatasets(srcPath)[0];
        double[] geoTransform = srcDataset.GetGeoTransform();
        double xReso = geoTransform[1] * RESOLUTION_MULTIPLE;
        double yReso = geoTransform[5] * RESOLUTION_MULTIPLE;

        String resampleResultPath = dstDirPath + RESAMPLE_RESULT_NAME;
        GdalUtils.virtualResample(srcPath, resampleResultPath, xReso, yReso);
    }

    /**
     * 最后的分割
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

    /**
     * 删除中间缓存
     */
    public static void deleteTemp(String dstDirPath) {
        File dstDir = new File(dstDirPath);
        if (dstDir.exists() && dstDir.isDirectory()) {
            File[] files = dstDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (!file.getName().contains(RESULT_NAME)) {
                        file.delete();
                    }
                }
            }
        }
    }

}
