package com.orbita.gdal_producer.util;

import org.gdal.gdal.Dataset;
import org.gdal.gdal.gdal;
import org.gdal.gdalconst.gdalconst;

public class BitTransfer {

    public static void main(String[] args) {
        for (short i = 1; i <= 2; i++) {
            bit16To10(
                    "D:\\Data\\red-east\\Result\\PushSweep\\20190831093330\\Result_" + i + ".tif",
                    "D:\\Data\\red-east\\Result\\PushSweep\\20190831093330\\推扫x2\\Result_" + i + ".tif"
            );
        }
    }

    static {
        gdal.AllRegister();
    }

    public static void bit16To10(String srcPath, String dstPath) {
        Dataset srcDataset = gdal.Open(srcPath);
        short[] raster = new short[srcDataset.GetRasterXSize() * srcDataset.GetRasterYSize()];
        srcDataset.GetRasterBand(1).ReadRaster(0, 0, srcDataset.GetRasterXSize(), srcDataset.GetRasterYSize(), gdalconst.GDT_UInt16, raster);

        Dataset dstDataset = srcDataset.GetDriver().Create(dstPath, srcDataset.GetRasterXSize(), srcDataset.GetRasterYSize(), 1, gdalconst.GDT_UInt16);
        for (int i = 0; i < raster.length; i++) {
            raster[i] = (short) (raster[i] >> 1);
        }
        dstDataset.GetRasterBand(1).WriteRaster(0, 0, dstDataset.GetRasterXSize(), dstDataset.GetRasterYSize(), gdalconst.GDT_UInt16, raster);
        dstDataset.SetGeoTransform(srcDataset.GetGeoTransform());
        dstDataset.SetProjection(srcDataset.GetProjection());
        dstDataset.FlushCache();
    }

}
