package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;
import org.gdal.gdal.Band;
import org.gdal.gdal.Dataset;
import org.gdal.gdalconst.gdalconst;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

public class TifScanner {

    private static final Integer DEFAUL_TIF_WIDTH = 5056;
    private static final Integer DEFAUL_TIF_HEIGHT = 5056;

    private static final Logger LOGGER = LoggerFactory.getLogger(TifScanner.class);

    public static void main(String[] args) {
//        scan("\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\red-east\\", "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\red-east\\tif.txt", 9999999);
        clearUse("\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\red-east\\tif.txt");
    }

    public static void scan(String srcDirPath, String txtPath, Integer maxAvgBandNum) {
        Collection<File> tifFiles = FileUtils.listFiles(new File(srcDirPath), new String[]{"tif"}, true);
        Set<String> tifPaths = new HashSet<>();

        tifFiles.parallelStream().forEach(tifFile -> {
            String tifPath = tifFile.getAbsolutePath();
            Dataset dataset = GdalUtils.buildDatasets(tifPath)[0];

            File file = new File(tifPath);
            int mb = (int) (FileUtils.sizeOf(file) / 1024 / 1024);

//            int avgBandNum = calcAvgBandNum(dataset);

            int avgBandNum = 0;
            if (dataset.GetRasterXSize() == DEFAUL_TIF_WIDTH && dataset.GetRasterYSize() == DEFAUL_TIF_HEIGHT && mb > 100 && avgBandNum < maxAvgBandNum) {
                tifPaths.add(tifPath + ";" + 0); // 0 代表已生产次数，防止多次重复
            }
        });

        try {
            FileUtils.writeLines(new File(txtPath), tifPaths);
        } catch (IOException e) {
            e.printStackTrace();
        }

        LOGGER.info(String.format("扫描到 %d 个 .tif 文件", tifPaths.size()));
    }

    public static void clearUse(String txtPath) {
        List<TifPath> tifPaths = read(txtPath);
        tifPaths.parallelStream().peek(tifPath -> tifPath.setUse(0)).collect(Collectors.toList());
        write(txtPath, tifPaths);
    }

    public static List<TifPath> read(String txtPath) {
        try {
            return FileUtils.readLines(new File(txtPath), Charset.defaultCharset()).stream().map(TifPath::parse).collect(Collectors.toList());
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void write(String txtPath, List<TifPath> paths) {
        try {
            FileUtils.writeLines(
                    new File(txtPath),
                    paths.stream().map(TifPath::toRow).collect(Collectors.toList())
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private static Integer calcAvgBandNum(Dataset dataset) {
        Band band = dataset.GetRasterBand(1);
        int[] raster = new int[dataset.GetRasterXSize() * dataset.GetRasterYSize()];
        band.ReadRaster(0, 0, dataset.GetRasterXSize(), dataset.GetRasterYSize(), gdalconst.GDT_Int32, raster);

        long count = 0;
        for (int i : raster) {
            count += i;
        }
        return Math.toIntExact(count / raster.length);
    }

    public static class TifPath implements Serializable {
        private String path;
        private Integer use = 0;

        public String toRow() {
            return path + ";" + use;
        }

        public static TifPath parse(String row) {
            String[] parts = row.split(";");
            TifPath tifPath = new TifPath();
            tifPath.setPath(parts[0].trim());
            tifPath.setUse(Integer.valueOf(parts[1].trim()));
            return tifPath;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public Integer getUse() {
            return use;
        }

        public void setUse(Integer use) {
            this.use = use;
        }
    }

}
