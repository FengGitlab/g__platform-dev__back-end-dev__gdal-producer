package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;
import org.gdal.gdal.Dataset;
import org.gdal.gdal.gdal;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class RedEastPhaseOneProducer {

    private static final Integer PRODUCE_AMOUNT = 255;
    private static final Integer ANGLE_DIVIDE = 450;

    //    private static final Double FIRST_RESAMPLE =
    private static final Double R = 6371004D;
    private static final Double H = 500000D;
    private static final Double IFOV = 2E-6;
    private static final Integer HALF_WIDTH = 521952;
    private static final Integer FINAL_WIDTH = 4096;
    private static final Integer FINAL_HEIGHT = 4096;

    public static final String WRITE_GEO_RESULT_PREFIX = "write_geo_";
    public static final String GRAY_RESULT_PREFIX = "gray_";
    public static final String CUT_CENTER_RESULT_PREFIX = "cut_center_";
    public static final String ALIGN_RESULT_NAME = "align.tif";
    public static final String HALF_CUT_LEFT_NAME = "half_left.tif";
    public static final String HALF_CUT_RIGHT_NAME = "half_right.tif";
    public static final String LEFT_CUT_PREFIX = "left_cut_";
    public static final String RIGHT_CUT_PREFIX = "right_cut_";
    public static final String LEFT_RESAMPLE_PREFIX = "left_resample_";
    public static final String RIGHT_RESAMPLE_PREFIX = "right_resample_";
    public static final String RESULT_NAME = "result.tif";
    public static final String EVENLY_CUT_RESULT_PREFIX = "result_";
    public static final String RESULT_PREFIX = "result";

    public static void main(String[] args) {
        try {
            String srcDirPath = "\\\\192.168.1.24\\weixindashuju_gongxiang\\临时共享盘\\red-east";
            for (int i = 0; i < 1; i++) {
               // String dstDirPath = "D:\\Result\\" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
                String dstDirPath = "D:\\Result\\20190818221905";
                new File(dstDirPath).mkdirs();
                produce(srcDirPath, dstDirPath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void produce(String srcDirPath, String dstDirPath) throws IOException {
        gdal.SetCacheMax(512);

        Date date0 = new Date();

        // writeGeo(srcDirPath, dstDirPath, 32); // 1242 s
        // System.err.println("write geo finished");

        //gray(srcDirPath, dstDirPath, 16);
        System.err.println("gray finished");

       // formatTifs(dstDirPath, dstDirPath, 16); // 697 s
        System.err.println("format tifs finished");

        //alignFormatedTifs(dstDirPath, dstDirPath); // 496 s
        System.err.println("align finished");

        String alignResultPath = dstDirPath + File.separator + ALIGN_RESULT_NAME;
       // halfCut(alignResultPath, dstDirPath); // 1953 s
        System.err.println("half cut finished");

        CalcResolutionResult calcResolutionResult = calcResolution();

        String halfCutLeftResultPath = dstDirPath + File.separator + HALF_CUT_LEFT_NAME;
        //leftCut(halfCutLeftResultPath, dstDirPath, calcResolutionResult, 16); // 2008 s
        System.err.println("left cut finished");

        String halfCutRightResultPath = dstDirPath + File.separator + HALF_CUT_RIGHT_NAME;
        //rightCut(halfCutRightResultPath, dstDirPath, calcResolutionResult, 16); // 2076 s
        System.err.println("right cut finished");

        //resample(dstDirPath, dstDirPath, calcResolutionResult);  // 4s
        System.err.println("resample finished");

        mergeAll(dstDirPath, dstDirPath); // 4812 s
        System.err.println("merge all finished");

        String resultPath = dstDirPath + File.separator + RESULT_NAME;
        cutEvenly(resultPath, dstDirPath, FINAL_WIDTH, 16); // 3220 s
        System.err.println("cut evenly finished");

        deleteTemp(dstDirPath);
        System.err.println("delete temp finished");

        Date date1 = new Date();
        System.err.println(String.format("all finished: %d s", (date1.getTime() - date0.getTime()) / 1000));
        // 19423 s
    }

    public static void gray(String srcDirPath, String dstDirPath, Integer nThreads) throws IOException {
        List<String> srcPaths = FileUtils.listFiles(new File(srcDirPath), new String[]{"tif"}, true)
                .stream().map(File::getAbsolutePath).collect(Collectors.toList());
        if (srcPaths.size() < PRODUCE_AMOUNT) {
            throw new IOException(String.format("数据量太小了（%d）", srcPaths.size()));
        }

        Collections.shuffle(srcPaths);

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(PRODUCE_AMOUNT);

        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            String srcPath = srcPaths.get(i);
            String copyResultPath = dstDirPath + File.separator + GRAY_RESULT_PREFIX + i + ".tif";

            executorService.submit(() -> {
                GdalUtils.gray(srcPath, copyResultPath);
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
     * 写入 RPC 信息
     */
    public static void writeGeo(String srcDirPath, String dstDirPath, Integer nThreads) throws IOException {
        List<String> srcPaths = FileUtils.listFiles(new File(srcDirPath), new String[]{"tif"}, true)
                .stream().map(File::getAbsolutePath).collect(Collectors.toList());
        if (srcPaths.size() < PRODUCE_AMOUNT) {
            throw new IOException(String.format("数据量太小了（%d）", srcPaths.size()));
        }

        Collections.shuffle(srcPaths);

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(PRODUCE_AMOUNT);

        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            String srcPath = srcPaths.get(i);
            String writeGeoResultPath = dstDirPath + File.separator + WRITE_GEO_RESULT_PREFIX + i + ".tif";

            executorService.submit(() -> {
                GdalUtils.writeGeo(srcPath, writeGeoResultPath);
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
     * 中心剪切
     */
    public static void cutCenter(String srcPath, String dstPath, Integer width, Integer height) {
        Dataset dataset = GdalUtils.buildDatasets(srcPath)[0];
        int xSize = dataset.GetRasterXSize();
        int ySize = dataset.GetRasterYSize();

        int xOffset = (xSize - width) / 2;
        int yOffset = (ySize - height) / 2;

        GdalUtils.cut(srcPath, dstPath, xOffset, yOffset, width, height);
    }

    /**
     * 将源文件进行格式化操作
     */
    public static void formatTifs(String srcDirPath, String dstDirPath, Integer nThreads) {
        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(PRODUCE_AMOUNT);

        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            String srcPath = srcDirPath + File.separator + GRAY_RESULT_PREFIX + i + ".tif";
            String cutCenterResultPath = dstDirPath + File.separator + CUT_CENTER_RESULT_PREFIX + i + ".tif";

            executorService.submit(() -> {
                cutCenter(srcPath, cutCenterResultPath, FINAL_WIDTH, FINAL_HEIGHT);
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
    public static void alignFormatedTifs(String srcDirPath, String dstDirPath) {
        String[] formatedTifPaths = new String[PRODUCE_AMOUNT];
        for (int i = 0; i < PRODUCE_AMOUNT; i++) {
            formatedTifPaths[i] = srcDirPath + File.separator + CUT_CENTER_RESULT_PREFIX + i + ".tif";
        }
        String alignResultPath = dstDirPath + File.separator + ALIGN_RESULT_NAME;
        GdalUtils.align(formatedTifPaths, alignResultPath, true);
    }

    /**
     * 切成两半
     */
    public static void halfCut(String srcPath, String dstDirPath) {
        CountDownLatch countDownLatch = new CountDownLatch(2);

        String dstPathLeft = dstDirPath + File.separator + HALF_CUT_LEFT_NAME;
        new Thread(() -> {
            GdalUtils.cut(srcPath, dstPathLeft, 0, 0, HALF_WIDTH, FINAL_HEIGHT);
            countDownLatch.countDown();
        }).start();

        String dstPathRight = dstDirPath + File.separator + HALF_CUT_RIGHT_NAME;
        new Thread(() -> {
            GdalUtils.cut(srcPath, dstPathRight, HALF_WIDTH, 0, HALF_WIDTH, FINAL_HEIGHT);
            countDownLatch.countDown();
        }).start();

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 分辨率计算，详情请参阅相关公式文档
     */
    public static CalcResolutionResult calcResolution() {
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        List<Integer> dxs = new ArrayList<>();

        for (int i = 0; i < ANGLE_DIVIDE; i++) {
            double angle = i / 10.0 + 0.1;

            double s0 = H + R;
            double a = (H + R) / R;
            double a0 = Math.toRadians(angle);
            double a1 = a0 + IFOV;
            double b0 = Math.sqrt(1 - a * a * Math.sin(a0) * Math.sin(a0));
            double p0 = Math.asin((a * Math.cos(a0) - b0) * Math.sin(a0));
            double lc = Math.sqrt(s0 * s0 + R * R - 2 * s0 * R * Math.cos(p0));
            double b1 = Math.sqrt(1 - a * a * Math.sin(a1) * Math.sin(a1));
            double p2 = Math.asin((a * Math.cos(a1) - b1) * Math.sin(a1));

            double gsdX = R * (p2 - p0);
            double gsdY = lc * IFOV;
            int dx = (int) (p0 * R);

            xs.add(gsdX);
            ys.add(gsdY);
            dxs.add(dx);
        }

        List<Integer> calcedDxs = new ArrayList<>();
        calcedDxs.add(dxs.get(0));
        for (int i = 1; i < dxs.size(); i++) {
            calcedDxs.add(i, dxs.get(i) - dxs.get(i - 1));
        }

        return new CalcResolutionResult(xs, ys, calcedDxs);
    }

    /**
     * 将左侧图像细分切割
     */
    public static void leftCut(String srcPath, String dstDirPath, CalcResolutionResult calcResolutionResult, Integer nThreads) {
        int xOffset = 0;

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(ANGLE_DIVIDE);

        for (int i = ANGLE_DIVIDE - 1; i >= 0; i--) {
            String leftCutResultPath = dstDirPath + File.separator + LEFT_CUT_PREFIX + i + ".tif";

            int finalXOffset = xOffset;
            int finalI = i;

            executorService.submit(() -> {
                GdalUtils.cut(srcPath, leftCutResultPath, finalXOffset, 0, calcResolutionResult.getDxs().get(finalI), FINAL_HEIGHT);
                countDownLatch.countDown();
            });

            xOffset += calcResolutionResult.getDxs().get(i);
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
    public static void rightCut(String srcPath, String dstDirPath, CalcResolutionResult calcResolutionResult, Integer nThreads) {
        int xOffset = 0;

        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(ANGLE_DIVIDE);

        for (int i = 0; i < ANGLE_DIVIDE; i++) {
            String leftCutResultPath = dstDirPath + File.separator + RIGHT_CUT_PREFIX + i + ".tif";

            int finalXOffset = xOffset;
            int finalI = i;
            executorService.submit(() -> {
                GdalUtils.cut(srcPath, leftCutResultPath, finalXOffset, 0, calcResolutionResult.getDxs().get(finalI), FINAL_HEIGHT);
                countDownLatch.countDown();
            });

            xOffset += calcResolutionResult.getDxs().get(i);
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
    public static void resample(String srcDirPath, String dstDirPath, CalcResolutionResult calcResolutionResult) {
        CountDownLatch countDownLatch = new CountDownLatch(ANGLE_DIVIDE);

        for (int i = 0; i < ANGLE_DIVIDE; i++) {
            String leftCutSrcPath = srcDirPath + File.separator + LEFT_CUT_PREFIX + i + ".tif";
            String leftResampleResultPath = dstDirPath + File.separator + LEFT_RESAMPLE_PREFIX + i + ".tif";
            Dataset leftSrcDataset = GdalUtils.buildDatasets(leftCutSrcPath)[0];

            double[] leftGeoTransform = leftSrcDataset.GetGeoTransform();
            double leftXReso = leftGeoTransform[1] * calcResolutionResult.getXs().get(i);
            double leftYReso = leftGeoTransform[5] * calcResolutionResult.getYs().get(i);
            GdalUtils.virtualResample(leftCutSrcPath, leftResampleResultPath, leftXReso, leftYReso);

            String rightCutSrcPath = srcDirPath + File.separator + RIGHT_CUT_PREFIX + i + ".tif";
            String rightResampleResultPath = dstDirPath + File.separator + RIGHT_RESAMPLE_PREFIX + i + ".tif";
            Dataset rightSrcDataset = GdalUtils.buildDatasets(rightCutSrcPath)[0];
            double[] rightGeoTransform = rightSrcDataset.GetGeoTransform();
            double rightXReso = rightGeoTransform[1] * calcResolutionResult.getXs().get(i);
            double rightYReso = rightGeoTransform[5] * calcResolutionResult.getYs().get(i);
            GdalUtils.virtualResample(rightCutSrcPath, rightResampleResultPath, rightXReso, rightYReso);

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
    public static void mergeAll(String srcDirPath, String dstDirPath) {
        String[] resampleSrcPaths = new String[ANGLE_DIVIDE * 2];

        for (int i = 0; i < ANGLE_DIVIDE; i++) {
            resampleSrcPaths[i] = srcDirPath + File.separator + LEFT_RESAMPLE_PREFIX + (ANGLE_DIVIDE - i - 1) + ".tif";
            resampleSrcPaths[ANGLE_DIVIDE + i] = srcDirPath + File.separator + RIGHT_RESAMPLE_PREFIX + i + ".tif";
        }
        String resultPath = dstDirPath + File.separator + RESULT_NAME;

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
            String resultPath = dstDirPath + File.separator + EVENLY_CUT_RESULT_PREFIX + i + ".tif";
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

    public static void deleteTemp(String dstDirPath) {
        System.gc();
        gdal.FinderClean();
        gdal.SetCacheMax(0);
        gdal.AllRegister();
        File dstDir = new File(dstDirPath);
        if (dstDir.exists() && dstDir.isDirectory()) {
            File[] files = dstDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (!file.getName().startsWith(RESULT_PREFIX)) {
                        file.delete();
                    }
                }
            }
        }
    }

    public static class CalcResolutionResult implements Serializable {

        private List<Double> xs;
        private List<Double> ys;
        private List<Integer> dxs;

        public CalcResolutionResult(List<Double> xs, List<Double> ys, List<Integer> dxs) {
            this.xs = xs;
            this.ys = ys;
            this.dxs = dxs;
        }

        public List<Double> getXs() {
            return xs;
        }

        public void setXs(List<Double> xs) {
            this.xs = xs;
        }

        public List<Double> getYs() {
            return ys;
        }

        public void setYs(List<Double> ys) {
            this.ys = ys;
        }

        public List<Integer> getDxs() {
            return dxs;
        }

        public void setDxs(List<Integer> dxs) {
            this.dxs = dxs;
        }
    }

}
