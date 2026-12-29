package com.orbita.gdal_producer.script;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Collection;

public class GeoserverPathChanger {

    public static void main(String[] args) {
        String dataDirPath = "G:\\obtdata\\wwwroot\\geoserver\\data\\workspaces\\lsqs1";
        Collection<File> files = FileUtils.listFiles(new File(dataDirPath), null, true);
        for (File file : files) {
            if (file.getName().equals("coveragestore.xml") || file.getName().equals("datastore.xml")) {
                try {
                    change(file.getAbsolutePath());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

    }

    //<url>file:///mnt/hgfs/obtdata/1th/32_black_ugly_water_1+10_1800_12/raster_img/122-03-black_ugly_water.tif</url>
    public static void change(String coverageStoreXmlPath) throws IOException {
        String content = FileUtils.readFileToString(new File(coverageStoreXmlPath), Charset.defaultCharset());
        content = content.replace("///mnt/hgfs/", "H:");
        content = content.replace("/mnt/hgfs/", "H:");
        FileUtils.writeStringToFile(new File(coverageStoreXmlPath), content, Charset.defaultCharset());
    }


}
