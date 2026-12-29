package com.orbita.gdal_producer.script;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.io.FileUtils;
import org.gdal.gdal.Dataset;
import org.gdal.gdal.gdal;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CenterCalculator {

    static {
        gdal.AllRegister();
    }

    public static void main(String[] args) {
        String dataDirPath = "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\临时盘\\chenzw\\rb";
        String outputPath  = "\\\\192.168.1.24\\weixindashuju_gongxiang\\平台系统开发部\\临时盘\\chenzw\\center.json";

        File dataDir = new File(dataDirPath);

        List<Map<String, Object>> results = new ArrayList<>();

        for (File policy : dataDir.listFiles()) {
            File firstDate = policy.listFiles()[0];

            String tifPath = firstDate.getAbsolutePath() + File.separator + firstDate.getName() + policy.getName() + ".tif";
            double[] center = calcCenter(tifPath);

            Map<String, Object> result = new HashMap<>();
            result.put("policyNumber", policy.getName());
            result.put("center", center);

            results.add(result);
        }

        try {
            FileUtils.writeStringToFile(new File(outputPath), JSONObject.toJSONString(results), Charset.defaultCharset());
        } catch (IOException e) {
            e.printStackTrace();
        }


    }

    public static double[] calcCenter(String filePath) {
        Dataset dataset = gdal.Open(filePath);
        int width = dataset.GetRasterXSize();
        int height = dataset.GetRasterYSize();

        double[] geoTransform = dataset.GetGeoTransform();

        double ulX = geoTransform[0];
        double ulY = geoTransform[3];
        double resoX = geoTransform[1];
        double resoY = geoTransform[5];

        double centerX = ulX + resoX * width / 2;
        double centerY = ulY + resoY * height / 2;

        return new double[]{centerX, centerY};
    }


}
