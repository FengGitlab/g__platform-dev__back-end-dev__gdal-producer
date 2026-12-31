package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.util.Collection;

public class LocalFileUtils {

    public static void main(String[] args) {
        String dirPath = "G:\\new-data";
        File[] dirs = new File(dirPath).listFiles();

        for (File dir : dirs) {
            Collection<File> tifs = FileUtils.listFiles(dir, new String[]{"tif"}, false);
            String resultDirPath = dir.getAbsolutePath()+ File.separator + "4_1000";
            String tileDirPath = dir.getAbsolutePath() + File.separator + "Tile";
//            new File(resultDirPath).mkdirs();
//            new File(tileDirPath).mkdirs();

            for (File tif : tifs) {
                if (tif.getName().contains("_")) {
                    String indexStr = tif.getName().substring(7);
                    indexStr = indexStr.substring(0, indexStr.length() - 4);
                    int index = Integer.parseInt(indexStr) + 1;
                    String finalName = "Result_" + index + ".tif";
                    String finalPath = tileDirPath + File.separator + finalName;
                    tif.renameTo(new File(finalPath));
                } else {
                    String finalName = "Result.tif";
                    String finalPath = resultDirPath + File.separator + finalName;
                    tif.renameTo(new File(finalPath));
                }
            }

        }
    }

}
