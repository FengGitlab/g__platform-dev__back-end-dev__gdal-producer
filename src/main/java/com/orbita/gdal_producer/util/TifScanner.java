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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class TifScanner {

    private static final Integer DEFAUL_TIF_WIDTH = 5056;
    private static final Integer DEFAUL_TIF_HEIGHT = 5056;

    private static final Logger LOGGER = LoggerFactory.getLogger(TifScanner.class);

    public static void main(String[] args) {
//        scan("D:\\Data\\red-east\\boat", "D:\\Data\\red-east\\tif.txt");
        scan("D:\\Data\\red-east\\100DATA", "D:\\Data\\red-east\\tif1.txt");
//        clearUse("\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\red-east\\tif.txt")
//        List<TifPath> tifPaths = read("D:\\Data\\red-east\\tif.txt");
//        String targetDir = "D:\\Data\\red-east\\boat";
//        tifPaths.forEach(tifPath -> {
//            File src = new File(tifPath.getPath());
//            try {
//                FileUtils.copyFile(new File(tifPath.getPath()), new File(targetDir + File.separator + src.getName()));
//                System.err.println(tifPath.getPath());
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        });


    }

    public static void scan(String srcDirPath, String txtPath) {
        Collection<File> tifFiles = FileUtils.listFiles(new File(srcDirPath), new String[]{"tif"}, true);

        List<SortPath> sortPaths = new ArrayList<>();

        tifFiles.parallelStream().forEach(tifFile -> {
            String tifPath = tifFile.getAbsolutePath();
            sortPaths.add(new SortPath(tifPath, 0));
//            String tifPath = tifFile.getAbsolutePath();
//            Dataset dataset = GdalUtils.buildDatasets(tifPath)[0];
//            if (dataset.GetRasterXSize() == DEFAUL_TIF_WIDTH && dataset.GetRasterYSize() == DEFAUL_TIF_HEIGHT) {
//                int avgBandNum = calcAvgBandNum(dataset);
//                sortPaths.add(new SortPath(tifPath, avgBandNum));
//            }
        });

//        sortPaths.sort(Comparator.comparingInt(SortPath::getAvgBand));

        try {
//            List<String> paths = sortPaths.subList(0, 400).stream().map(SortPath::getPath).collect(Collectors.toList());
            List<String> paths = sortPaths.stream().map(SortPath::getPath).collect(Collectors.toList());

            FileUtils.writeLines(new File(txtPath), paths);

            LOGGER.info(String.format("保存 %d 个 .tif 文件", paths.size()));
        } catch (IOException e) {
            e.printStackTrace();
        }


    }

    private static class SortPath implements Serializable {

        private String path;

        private Integer avgBand;

        public SortPath(String path, Integer avgBand) {
            this.path = path;
            this.avgBand = avgBand;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public Integer getAvgBand() {
            return avgBand;
        }

        public void setAvgBand(Integer avgBand) {
            this.avgBand = avgBand;
        }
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
            //tifPath.setUse(Integer.valueOf(parts[1].trim()));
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
