package com.orbita.gdal_producer.util;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CsvReader {

    public static List<List<String>> read(String filePath, Charset charset) throws IOException {
        List<List<String>> result = new ArrayList<>();

        List<String> rows = FileUtils.readLines(new File(filePath), charset);
        for (String row : rows) {
            List<String> cells = Arrays.asList(row.split(","));
            result.add(cells);
        }

        return result;
    }

}
