package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

public class JpgCopy {

    public static void main(String[] args) throws IOException {
        String dir = "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\red-east";
        String dst = "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\TIF数据\\jpg";
        Collection<File> files = FileUtils.listFiles(new File(dir), new String[]{"jpg"}, true);
        for (File file : files) {
            FileUtils.copyFile(file, new File(dst + File.separator + file.getName()));
        }
    }

}
