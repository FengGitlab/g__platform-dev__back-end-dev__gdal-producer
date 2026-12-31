package com.orbita.gdal_producer.util;

import org.apache.commons.io.FilenameUtils;
import org.gdal.gdal.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Arrays;
import java.util.Date;
import java.util.UUID;
import java.util.Vector;
import java.util.concurrent.CountDownLatch;

public class GdalUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(GdalUtils.class);

    private static final String MERGE_TEMP_NAME = "merge_temp.vrt";
    private static final String MERGE_TEMP_PREFIX = "merge_temp_";

    static {
        gdal.AllRegister();
        gdal.SetConfigOption("GDAL_MAX_DATASET_POOL_SIZE", String.valueOf(1000));
        LOGGER.info("-> Gdal all registered.");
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
     * 关闭 Dataset
     */
    public static void closeDatasets(Dataset... datasets) {
        for (Dataset dataset : datasets) {
            dataset.FlushCache();
            dataset.delete();
        }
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
        WarpOptions warpOptions = new WarpOptions(buildOptions("-rpc"));
        gdal.Warp(dstPath, buildDatasets(srcPath), warpOptions).FlushCache();
    }

    /**
     * 转换为灰度值
     */
    public static void gray(String srcPath, String dstPath) {
        TranslateOptions translateOptions = new TranslateOptions(
                buildOptions("-expand", "gray")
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

            String tempPathPrefix = threads == 1 ? FilenameUtils.removeExtension(dstPath) : FilenameUtils.getFullPath(dstPath) + File.separator + MERGE_TEMP_PREFIX + i + "_" + UUID.randomUUID();
            String mergeVrtTempPath = tempPathPrefix + ".vrt";
            String mergeTifTempPath = tempPathPrefix + ".tif";
            mergeTifTempPaths[i] = mergeTifTempPath;
            new Thread(() -> {
                BuildVRTOptions buildVRTOptions = new BuildVRTOptions(
                        buildOptions("-overwrite", "-resolution", "highest") //"-srcnodata", String.valueOf(0), "-hidenodata"
                );
                System.err.println(mergeVrtTempPath + ", " + mergeTifTempPath);
               gdal.BuildVRT(mergeVrtTempPath, buildDatasets(partialSrcPaths), buildVRTOptions).FlushCache();
                gdal.Translate(mergeTifTempPath, buildDatasets(mergeVrtTempPath)[0], new TranslateOptions(buildOptions())).FlushCache();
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
     * 将图像整齐地拼在一起
     */
    public static void align(String[] srcPaths, String dstPath, Boolean isHorizontal) {
        if (isHorizontal == null) isHorizontal = true;

        Dataset[] srcDatasets = buildDatasets(srcPaths);
        double[] holderGeoTransform = new double[]{0, 0.00001, 0, 0, 0, -0.00001};

        String dstParentPath = FilenameUtils.getFullPath(dstPath);
        String[] srcTempPaths = new String[srcPaths.length];
        int prevOffset = 0;
        for (int i = 0; i < srcDatasets.length; i++) {
            String srcTempPath = dstParentPath + "align_temp_" + i + ".tif";

            Dataset srcDataset = srcDatasets[i];
            Dataset srcTempDataset = srcDataset.GetDriver().CreateCopy(srcTempPath, srcDataset, 1);

            if (isHorizontal) {
                holderGeoTransform[0] = holderGeoTransform[0] + prevOffset * holderGeoTransform[1];
                prevOffset = srcTempDataset.getRasterXSize();
            } else {
                holderGeoTransform[3] = holderGeoTransform[3] + prevOffset * holderGeoTransform[5];
                prevOffset = srcTempDataset.getRasterYSize();
            }

            holderGeoTransform = Arrays.copyOf(holderGeoTransform, 6);
            srcTempDataset.SetGeoTransform(holderGeoTransform);
            srcTempDataset.FlushCache();

            srcTempPaths[i] = srcTempPath;
        }

        virtualMerge(srcTempPaths, dstPath);
    }


    public static void main(String[] args) {
        String srcPath = "D:\\Data\\east-red\\2th\\VCM2_20190513103620\\VCM2_20190513103620_0045_L1_MSS_CCD5\\VCM2_20190513103620_0045_L1_MSS_CCD5.tif";
//        writeGeo(srcPath, dstPath);
//        resample(dstPath, "D:\\Result\\geo_2.tiff", 0.00001);
//        cutCenter("D:\\Result\\geo_2.tiff", "D:\\Result\\geo_3.tiff", 4096, 4096);, "D:\\Data\\merge_data\\RPC_02_4.tif"
        String[] srcPaths = {"D:\\Data\\merge_data\\RPC_02_1.tif", "D:\\Data\\merge_data\\RPC_02_2.tif", "D:\\Data\\merge_data\\RPC_02_3.tif", "D:\\Data\\merge_data\\RPC_02_4.tif"};
//        String[] srcPaths1 = {"D:\\Result\\align_temp_0.tif", "D:\\Result\\align_temp_1.tif", "D:\\Result\\align_temp_2.tif", "D:\\Result\\align_temp_3.tif"};
        String dstPath = "D:\\Data\\merge_data\\RPC.tif";
//        merge(srcPaths, dstPath);
//        align(srcPaths, dstPath, true);
//        merge(srcPaths1, dstPath);

//        merge(srcPaths, dstPath, 16);

        Date date1 = new Date();
//        virtualResample("D:\\Data\\merge_data\\RPC_02_1.tif","D:\\Data\\merge_data\\RPC.vrt", 0.0005, 0.0005);
        // resample("D:\\Data\\merge_data\\RPC_02_1.tif", "D:\\Data\\merge_data\\RPC1.tif", 0.0005, 0.0005);
        Date date2 = new Date();
        //    System.err.println(date2.getTime() - date1.getTime()); //39

        // Dataset dataset= gdal.Open("D:\\Result\\20190818000208\\result.tif");
        // Dataset dataset= gdal.Open("\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\临时盘\\chenh\\Result_Merge.tif");
        // System.err.println(Arrays.toString(dataset.GetGeoTransform()));
        RedEastPhaseOneProducer.CalcResolutionResult result = RedEastPhaseOneProducer.calcResolution();
        for (int i : result.getDxs()) {
            System.err.println(i);
        }


        gdal.FinderClean();


    }


}
