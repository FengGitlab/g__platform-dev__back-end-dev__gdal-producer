package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.gdal.gdal.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

public class GdalUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(GdalUtils.class);

    private static final Double R = 6371004D;
    private static final Double IFOV = 2E-6;

    private static final String MERGE_TEMP_NAME = "merge_temp.vrt";
    private static final String MERGE_TEMP_PREFIX = "merge_temp_";


    static {
        gdal.AllRegister();
        gdal.SetCacheMax(512);
        gdal.SetConfigOption("GDAL_MAX_DATASET_POOL_SIZE", String.valueOf(1000));
        LOGGER.info("Gdal all registered");
    }

    /**
     * 扫描 TIF
     */
    public static String[] scan(String srcDirPath, Integer amount) throws IOException {
        List<String> srcPaths = FileUtils.listFiles(new File(srcDirPath), new String[]{"tif"}, true)
                .stream().map(File::getAbsolutePath).collect(Collectors.toList());
        if (srcPaths.size() < amount) {
            throw new IOException(String.format("数据量太小了（%d）", srcPaths.size()));
        }
        Collections.shuffle(srcPaths);
        return srcPaths.subList(0, amount).toArray(new String[0]);
    }

    /**
     * 分配 TIF
     */
    public static String[] getPaths(String txtPath, Integer amount, Integer maxUse) throws IOException {
        List<TifScanner.TifPath> tifPaths = TifScanner.read(txtPath);


        Collections.shuffle(tifPaths);
        List<String> produceTifs = new ArrayList<>();

        while (true) {
            int index = new Random().nextInt(tifPaths.size());

            TifScanner.TifPath tifPath = tifPaths.get(index);
            if (tifPath.getUse() >= maxUse) {
                continue;
            }
            if (produceTifs.size() >= amount) {
                break;
            }
            produceTifs.add(tifPath.getPath());
            tifPath.setUse(tifPath.getUse() + 1);
        }



//        for (TifScanner.TifPath tifPath : tifPaths) {
//            if (tifPath.getUse() >= maxUse) {
//                continue;
//            }
//            if (produceTifs.size() >= amount) {
//                break;
//            }
//
//            produceTifs.add(tifPath.getPath());
//            tifPath.setUse(tifPath.getUse() + 1);
//        }



//        if (produceTifs.size() < amount) {
//            throw new IOException("生产数量不足");
//        }

        TifScanner.write(txtPath, tifPaths);

        return produceTifs.toArray(new String[0]);
    }

    /**
     * 简化 Dataset 构建
     */
    public static Dataset[] buildDatasets(String... srcPaths) {
        Dataset[] srcDatasets = new Dataset[srcPaths.length];
        for (int i = 0; i < srcPaths.length; i++) {
            srcDatasets[i] = gdal.Open(srcPaths[i]);
        }
        return srcDatasets;
    }

    /**
     * 简化 Option 构建
     */
    public static Vector<String> buildOptions(String... options) {
        return new Vector<>(Arrays.asList(options));
    }

    /**
     * 计算线程数
     */
    public static Integer calcThreads(Integer total, Integer amountPerThread) {
        return total % amountPerThread == 0 ? total / amountPerThread : total / amountPerThread + 1;
    }

    /**
     * 计算本次循环数量
     */
    public static Integer calcAmount(Integer total, Integer amountPerThread, Integer loopIndex) {
        int threads = calcThreads(total, amountPerThread);
        return (loopIndex < threads - 1 || total % amountPerThread == 0)
                ? amountPerThread : total % amountPerThread;
    }

    /**
     * 根据 _rpc.txt 文件写入坐标信息
     */
    public static void writeGeo(String srcPath, String dstPath) {
        WarpOptions warpOptions = new WarpOptions(buildOptions("-multi", "-rpc"));
        gdal.Warp(dstPath, buildDatasets(srcPath), warpOptions).FlushCache();
    }

    /**
     * 转换为灰度值
     */
    public static void gray(String srcPath, String dstPath, Integer band) {
        TranslateOptions translateOptions = new TranslateOptions(
                buildOptions( "-b", String.valueOf(band))
        );
        gdal.Translate(dstPath, buildDatasets(srcPath)[0], translateOptions).FlushCache();
    }

    /**
     * 重采样
     */
    public static void resample(String srcPath, String dstPath, Double xReso, Double yReso) {
        TranslateOptions translateOptions = new TranslateOptions(
                buildOptions("-tr", String.valueOf(Math.abs(xReso)), String.valueOf(Math.abs(yReso)))
        );
        gdal.Translate(dstPath, buildDatasets(srcPath)[0], translateOptions).FlushCache();
    }

    /**
     * 虚拟重采样
     */
    public static void virtualResample(String srcPath, String dstPath, Double xReso, Double yReso) {
        BuildVRTOptions buildVRTOptions = new BuildVRTOptions(
                buildOptions("-tr", String.valueOf(Math.abs(xReso)), String.valueOf(Math.abs(yReso)), "-overwrite")
        );
        gdal.BuildVRT(dstPath, buildDatasets(srcPath), buildVRTOptions).FlushCache();
    }

    /**
     * 重采样
     */
    public static void resample(String srcPath, String dstPath, Integer width, Integer height) {
        TranslateOptions translateOptions = new TranslateOptions(
                buildOptions("-outsize", String.valueOf(width), String.valueOf(height))
        );
        gdal.Translate(dstPath, buildDatasets(srcPath)[0], translateOptions).FlushCache();
    }

    /**
     * 多线程拼接
     */
    public static void merge(String[] srcPaths, String dstPath, Integer nThreads) {
        if (srcPaths.length == 1) return;

        int threads = calcThreads(srcPaths.length, nThreads);

        CountDownLatch countDownLatch = new CountDownLatch(threads);

        String[] mergeTifTempPaths = new String[threads];
        for (int i = 0; i < threads; i++) {
            String[] partialSrcPaths = new String[calcAmount(srcPaths.length, nThreads, i)];
            System.arraycopy(srcPaths, i * nThreads, partialSrcPaths, 0, partialSrcPaths.length);

            String tempPathPrefix = threads == 1 ? FilenameUtils.removeExtension(dstPath) : FilenameUtils.getFullPath(dstPath) + MERGE_TEMP_PREFIX + i + "_" + UUID.randomUUID();
            String mergeVrtTempPath = tempPathPrefix + ".vrt";
            String mergeTifTempPath = tempPathPrefix + ".tif";
            mergeTifTempPaths[i] = mergeTifTempPath;
            new Thread(() -> {
                BuildVRTOptions buildVRTOptions = new BuildVRTOptions(
                        buildOptions("-overwrite", "-resolution", "highest","-srcnodata", String.valueOf(0), "-hidenodata", "-allow_projection_difference") //"-srcnodata", String.valueOf(0), "-hidenodata"
                );
                gdal.BuildVRT(mergeVrtTempPath, buildDatasets(partialSrcPaths), buildVRTOptions).FlushCache();
                gdal.Translate(
                        mergeTifTempPath,
                        buildDatasets(mergeVrtTempPath)[0],
                        new TranslateOptions(buildOptions())
                ).FlushCache();
                countDownLatch.countDown();
            }).start();
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        merge(mergeTifTempPaths, dstPath, nThreads);
    }

    /**
     * 虚拟拼接
     */
    public static void virtualMerge(String[] srcPaths, String dstPath) {
        BuildVRTOptions buildVRTOptions = new BuildVRTOptions(
                buildOptions("-overwrite", "-a_srs", "EPSG:4326")
        );
        gdal.BuildVRT(dstPath, buildDatasets(srcPaths), buildVRTOptions).FlushCache();
    }

    /**
     * 剪切
     */
    public static void cut(String srcPath, String dstPath, Integer xOffset, Integer yOffset, Integer width, Integer height) {
        TranslateOptions translateOptions = new TranslateOptions(
                buildOptions(
                        "-strict",
                        "-srcwin",
                        String.valueOf(xOffset),
                        String.valueOf(yOffset),
                        String.valueOf(width),
                        String.valueOf(height)
                )
        );
        gdal.Translate(dstPath, buildDatasets(srcPath)[0], translateOptions).FlushCache();
    }

    /**
     * 分辨率计算，详情请参阅相关公式文档
     */
    public static CalcResolutionResult calcResolution(Double angleStart, Double angleEnd, Double step, Double height) {
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        List<Integer> dxs = new ArrayList<>();

        int angleDivide = (int) ((angleEnd - angleStart) / step);
        for (int i = 0; i <= angleDivide; i++) {
            double angle = angleStart + i * step;

            double s0 = height + R;
            double a = s0 / R;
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
        for (int i = 1; i < dxs.size(); i++) {
            calcedDxs.add((int) ((dxs.get(i) - dxs.get(i - 1))));
        }

        return new CalcResolutionResult(xs, ys, calcedDxs);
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

    public static void main(String[] args) {
        String srcPath = "D:\\Data\\east-red\\2th\\VCM2_20190513103620\\VCM2_20190513103620_0045_L1_MSS_CCD5\\VCM2_20190513103620_0045_L1_MSS_CCD5.tif";
        String[] srcPaths = {"D:\\Data\\merge_data\\RPC_02_1.tif", "D:\\Data\\merge_data\\RPC_02_2.tif", "D:\\Data\\merge_data\\RPC_02_3.tif", "D:\\Data\\merge_data\\RPC_02_4.tif"};
        String dstPath = "D:\\Data\\merge_data\\RPC.tif";

        Date date1 = new Date();
        Date date2 = new Date();

        merge(srcPaths, dstPath, 4);
        try {
            FileUtils.forceDelete(new File(dstPath));
        } catch (IOException e) {
            e.printStackTrace();
        }


    }


}
