package com.orbita.gdal_producer.util;

import org.gdal.gdal.Dataset;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CoastlineBuilder {

//    private static final Logger LOGGER = LoggerFactory.getLogger(CoastlineBuilder.class);
//
//    static {
//        gdal.AllRegister();
//        gdal.SetCacheMax(512);
//        gdal.SetConfigOption("GDAL_MAX_DATASET_POOL_SIZE", String.valueOf(1000));
//        LOGGER.info("Gdal all registered");
//    }

    //40448 * 20224
    //0.9
    //
    //45000 * 22500
    //1

    public static void main(String[] args) {
        String tif = "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\临时盘\\chenh\\东方红\\下载数据\\Rectangle_#2_卫图\\Rectangle_#2_卫图_Level_17.tif";
        String dir = "D:\\Data\\red-east\\coastline\\";


//        GdalUtils.cut(tif, dir + "1.tif", 8200, 0, 15000, 5000);
//        GdalUtils.cut(tif, dir + "2.tif", 23200, 0, 19500, 3500);
//        GdalUtils.cut(tif, dir + "3.tif", 42700, 0, 10500, 3500);

//        GdalUtils.merge(new String[] {dir + "2.tif", dir + "3.tif"}, dir + "up.tif", 4);

//        Dataset dataset = GdalUtils.buildDatasets(dir + "up.tif")[0];
//        Dataset upAligned = dataset.GetDriver().CreateCopy(dir + "up_align.tif",dataset, 1);
//
//        double[] geoTransform = new double[]{0, 0.000009, 0, 0, 0, -0.000009};
//        upAligned.SetGeoTransform(geoTransform);
//        upAligned.FlushCache();

//        GdalUtils.gray(dir + "up_align.tif", dir + "up_gray.tif", 1);

//        alignBoat();

//        GdalUtils.cut(dir + "boat.tif", dir + "boat_cut.tif", 0, 0, 30000, 5056);
//        GdalUtils.gray(dir + "boat_cut.tif", dir + "boat_gray.tif", 1);

//       Dataset[] datasets=  GdalUtils.buildDatasets(dir + "boat_gray.tif", dir + "up_gray.tif");
//        for (Dataset dataset : datasets) {
//            dataset.SetProjection("");
//            dataset.FlushCache();
//           String projection = dataset.GetGCPProjection();
//            System.err.println(projection);
//        }

//        GdalUtils.merge(new String[] {dir + "boat_gray.tif", dir + "up_gray.tif"}, dir + "right.tif", 4);

//        GdalUtils.cut(dir + "right.tif", dir + "right_cut.tif", 0, 0, 30000, 5000);
//        GdalUtils.gray(dir + "1.tif", dir + "1_gray.tif", 1);

//        alignRow();

//        String[] graySrcs = new String[36];
//        for (int i = 1; i <= 36; i++) {
//            graySrcs[i - 1] = "D:\\Data\\red-east\\boat36\\ (" + i + ").tif";
//        }
//        gray(graySrcs, dir, 4);

//        alignTifs(dir, dir);

//        GdalUtils.cut(dir + "gray_align.tif", dir + "gray_align_cut.tif", 0, 0, 45000, 17500);

        Dataset[] datasets = GdalUtils.buildDatasets(dir + "gray_align_cut.tif", dir + "row_merge.tif");
        Dataset grayAlign = datasets[0];
        Dataset rowMerge = datasets[1];

        Dataset grayAlignTrans = grayAlign.GetDriver().CreateCopy(dir + "gray_align_trans.tif", grayAlign, 1);
        Dataset rowMergeTrans = rowMerge.GetDriver().CreateCopy(dir + "row_merge_trans.tif", rowMerge, 1);
        double[] grayTransform = new double[]{0, 0.000009, 0, -5000 * 0.000009, 0, -0.000009};
        double[] rowTransform = new double[]{0, 0.000009, 0, 0, 0, -0.000009};
        grayAlignTrans.SetGeoTransform(grayTransform);
        rowMergeTrans.SetGeoTransform(rowTransform);
        grayAlignTrans.FlushCache();
        rowMergeTrans.FlushCache();

        GdalUtils.merge(new String[]{dir + "gray_align_trans.tif", dir + "row_merge_trans.tif"}, dir + "big_merge.tif", 4);


    }

    public static void alignBoat() {
        String dir = "D:\\Data\\red-east\\coastline\\";
        String boat = "D:\\Data\\red-east\\boat\\";

        Dataset[] datasets = GdalUtils.buildDatasets(
                boat + "VCM1_20190614202980_0047_L1_MSS_CCD5.tif",
                boat + "VCM1_20190614202980_0048_L1_MSS_CCD5.tif",
                boat + "VCM1_20190725201580_0067_L1_MSS_CCD2.tif",
                boat + "VCM1_20190725214721_0060_L1_MSS_CCD4.tif",
                boat + "VCM1_20190725214721_0063_L1_MSS_CCD5.tif",
                boat + "VCM1_20190725214721_0065_L1_MSS_CCD5.tif"
        );

        double ulX = 0;
        double ulY = -3500 * 0.000009;

        String[] tempPaths = new String[datasets.length];

        for (int i = 0; i < datasets.length; i++) {
            String srcTempPath = dir + "align_" + i + ".tif";
            Dataset srcDataset = datasets[i];
            Dataset srcTempDataset = srcDataset.GetDriver().CreateCopy(srcTempPath, srcDataset, 1);

            double[] geoTransform = new double[]{ulX, 0.000009, 0, ulY, 0, -0.000009};

            srcTempDataset.SetGeoTransform(geoTransform);
            srcTempDataset.FlushCache();

            ulX += srcDataset.GetRasterXSize() * geoTransform[1];

            tempPaths[i] = srcTempPath;
        }

        GdalUtils.merge(tempPaths, dir + "boat.tif", 4);

    }

    public static void alignRow() {
        String dir = "D:\\Data\\red-east\\coastline\\";

        Dataset[] datasets = GdalUtils.buildDatasets(
                dir + "1_gray.tif",
                dir + "right_cut.tif"
        );

        double ulX = 0;
        double ulY = 0;

        String[] tempPaths = new String[datasets.length];

        for (int i = 0; i < datasets.length; i++) {
            String srcTempPath = dir + "row_" + i + ".tif";
            Dataset srcDataset = datasets[i];
            Dataset srcTempDataset = srcDataset.GetDriver().CreateCopy(srcTempPath, srcDataset, 1);

            double[] geoTransform = new double[]{ulX, 0.000009, 0, ulY, 0, -0.000009};

            srcTempDataset.SetGeoTransform(geoTransform);
            srcTempDataset.FlushCache();

            ulX += srcDataset.GetRasterXSize() * geoTransform[1];

            tempPaths[i] = srcTempPath;
        }

        GdalUtils.merge(tempPaths, dir + "row_merge.tif", 4);

    }

    public static void gray(String[] srcPaths, String dstDirPath, Integer nThreads) {
        ExecutorService executorService = Executors.newFixedThreadPool(nThreads);
        CountDownLatch countDownLatch = new CountDownLatch(36);

        for (int i = 0; i < srcPaths.length; i++) {
            String srcPath = srcPaths[i];
            String grayResultPath = dstDirPath + "gray_boat_" + i + ".tif";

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

    public static void alignTifs(String srcDirPath, String dstDirPath) {
        String[] formatedTifPaths = new String[36];
        for (int i = 0; i < formatedTifPaths.length; i++) {
            formatedTifPaths[i] = srcDirPath + "gray_boat_" + i + ".tif";
        }

        Dataset[] srcDatasets = GdalUtils.buildDatasets(formatedTifPaths);
        double ulX = 0;
        double ulY = 0;

        String[] srcTempPaths = new String[formatedTifPaths.length];

        double minY = Double.MAX_VALUE;
        for (int i = 0; i < srcDatasets.length; i++) {
            String srcTempPath = dstDirPath + "gray_align_" + i + ".tif";
            Dataset srcDataset = srcDatasets[i];
            Dataset srcTempDataset = srcDataset.GetDriver().CreateCopy(srcTempPath, srcDataset, 1);

            double[] geoTransform = new double[]{ulX, 0.000009, 0, ulY, 0, -0.000009};

            srcTempDataset.SetGeoTransform(geoTransform);
            srcTempDataset.FlushCache();

            if (minY > srcDataset.GetRasterYSize() * -geoTransform[5]) {
                minY = srcDataset.GetRasterYSize() * -geoTransform[5];
            }
            ulX += srcDataset.GetRasterXSize() * geoTransform[1];
            if ((i + 1) % 9 == 0) {
                ulX = 0;
                ulY -= minY;
                minY = Double.MAX_VALUE;
            }

            srcTempPaths[i] = srcTempPath;
        }

        String alignResultPath = dstDirPath + "gray_align.tif";
        GdalUtils.virtualMerge(srcTempPaths, alignResultPath);
    }

}
