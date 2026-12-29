package com.orbita.gdal_producer.util;

import org.gdal.gdal.Band;
import org.gdal.gdal.Dataset;
import org.gdal.gdal.gdal;
import org.gdal.gdalconst.gdalconst;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public class AuxiliaryDataGenerator {

    public static void main(String[] args) {
        for (short i = 0; i < 2; i++) {
            try {
//                generateV2_2(
//                        "E:\\Document\\2019\\东方红\\GNSS_xi_decode.csv",
//                        "E:\\Document\\2019\\东方红\\AOCS_xi_decode.csv",
//                        "D:\\Data\\red-east\\boad_push_sweep\\20200801102224\\result_" + i + ".tif",
//                        "D:\\Data\\red-east\\boad_push_sweep\\20200801102224\\result_" + i + ".RAW",
//                        i
//                );
                generateV2_2(
                        "E:\\Document\\2019\\东方红\\GNSS_xi_decode.csv",
                        "E:\\Document\\2019\\东方红\\AOCS_xi_decode.csv",
                        "D:\\Data\\red-east\\coastline\\result\\result_" + i + ".tif",
                        "D:\\Data\\red-east\\coastline\\result\\result_" + i + ".RAW",
                        i
                );
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void generateV2_2(String gnssPath, String aocsPath, String tifPath, String dstPath, Short index) throws IOException {
        List<List<Short>> tifRows = readTifRows(tifPath);
        List<List<String>> gnssCells = CsvReader.read(gnssPath, Charset.forName("GBK"));
        List<List<String>> aocsCells = CsvReader.read(aocsPath, Charset.forName("GBK"));
        List<String> gnssRow = gnssCells.get(2 + index / 5);
        List<String> aocsRow = aocsCells.get(3 + index);

        // 第一行 6844
        // 相机辅助数据
        String camera1_4 = toHexString(Integer.parseInt(gnssRow.get(0))); // GPS秒信息
        String camera5 = "55"; // GPS秒信息更新状态
        String camera6 = "11"; // GPS同步
        String camera7_8 = "0000"; // 秒脉冲信号计数
        String camera9_10 = "0000"; // 毫秒计数
        String camera11_12 = "0000"; // 微秒计数
        String camera13_5120 = strLoop("00", 6816); // 填充0
        String camera = camera1_4 + camera5 + camera6 + camera7_8 + camera9_10 + camera11_12 + camera13_5120;

        String firstRow = generateFrameHeadBinary(index, (short) 0) + hexStringToBinaryString(camera); //6844

        // 第二行 6844
        // 卫星姿态数据314
        String attitude1 = toHexString(Double.parseDouble(aocsRow.get(0)));  // 时间戳
        StringBuilder attitude2 = new StringBuilder(); // 单个CCD经度和纬度
        for (int i = 2; i > 0; i--) {
            // F=SX*360/2^30
            float f = Float.parseFloat(aocsRow.get(i));
            int x = (int) (f * Math.pow(2, 30) / 360);
            attitude2.append(toHexString(x));
        }
        String attitude3 = strLoop("00", 138); // 填充0
        String attitude4 = toHexString(Double.parseDouble(aocsRow.get(0))); // 姿态时间
        String attitude5 = strLoop("00", 104); // 填充0
        StringBuilder attitude6 = new StringBuilder(); // 周期内第1~5组姿态四元数
        for (int i = 21; i <= 41; i += 5) {
            for (int j = 1; j <= 4; j++) {
                // F=SX/32767
                float f = Float.parseFloat(aocsRow.get(i + j));
                short x = (short) (f * 32767);
                System.err.println(f + ", " + x + ", " + toHexString(x));
                attitude6.append(toHexString(x));
            }
        }

        String attitude7 = strLoop("00", 8); // 填充0
        String attitude = attitude1 + attitude2 + attitude3 + attitude4 + attitude5 + attitude6 + attitude7;

        // 卫星轨道数据
        String orbit1 = toHexString(Integer.parseInt(gnssRow.get(0))); // UTC累计秒整数
        StringBuilder orbit2 = new StringBuilder(); // 卫星位置X Y Z方向
        for (int i = 0; i < 3; i++) {
            // F=SX*0.1
            float f = Float.parseFloat(gnssRow.get(7 + i));
            int x = (int) (f / 0.1);
            orbit2.append(toHexString(x));
        }
        StringBuilder orbit3 = new StringBuilder(); // 卫星速度X Y Z方向
        for (int i = 0; i < 3; i++) {
            // F=SX*0.01
            float f = Float.parseFloat(gnssRow.get(10 + i));
            int x = (int) (f / 0.01);
            orbit3.append(toHexString(x));
        }
        float f4 = Float.parseFloat(gnssRow.get(1));  // 轨道半长轴 F=UX*0.1
        int x4 = (int) (f4 / 0.1);
        String orbit4 = toHexString(x4);
        float f5 = Float.parseFloat(gnssRow.get(2)); // 轨道偏心率 F=UX*3*10^-3*2^-27
        int x5 = (int) (f5 / (3E-3 * Math.pow(2, -27)));
        String orbit5 = toHexString(x5);
        StringBuilder orbit6 = new StringBuilder(); // 轨道倾角 升交点赤经 近地点角距 平近点角
        for (int i = 0; i < 4; i++) {
            // F=UX*PI*2^-30
            float f = Float.parseFloat(gnssRow.get(3 + i));
            int x = (int) (f / (Math.PI * Math.pow(2, -30)));
            orbit6.append(toHexString(x));
        }
        String orbit7 = "9C"; // 定位标记, 定轨数据类型, 定位类型
        String orbit8 = strLoop("00", 27);  // 填充0
        String orbit = orbit1 + orbit2 + orbit3 + orbit4 + orbit5 + orbit6 + orbit7 + orbit8;

        String secondRow = generateFrameHeadBinary(index, (short) 1) + hexStringToBinaryString(attitude + orbit + strLoop("00", 6434));

        StringBuilder imageRows = new StringBuilder();
        for (short i = 0; i < tifRows.size(); i++) {
            List<Short> tifRow = tifRows.get(i);

            // 影像
            String imageBinary = rowToBinary(tifRow); // 6828
            String imageRow = generateFrameHeadBinary(index, (short) (i + 2)) + imageBinary;

            imageRows.append(imageRow);
        }

        String totalRows = firstRow + secondRow + imageRows;

        DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(new File(dstPath)));

        for (int j = 0; j < totalRows.length(); j += 8) {
            int b = Integer.parseInt(totalRows.substring(j, j + 8), 2);
            dataOutputStream.write(b);
        }

        dataOutputStream.flush();
        dataOutputStream.close();
    }



    /**
     * 当量
     */
    public static int lngLat(int source) {
        return (int) (source * Math.pow(2, 30) / 360 * 360 / Math.pow(2, 30));
    }

    private static String generateFrameHeadBinary(Short index, Short row) {
        // 数据帧格式
        String frame1 = "EB90EB90"; // 同步头
        String frame2 = "EB90EB90"; // 同步头
        String frame3 = "A0100000"; // 数据来源与格式
        String frame4 = toHexString(index) + toHexString(row); // 帧计数与帧内行计数（5120行）
        String frame = frame1 + frame2 + frame3 + frame4;
        return hexStringToBinaryString(frame);
    }

    private static byte[] binaryStringToByteArray(String str) {
        byte[] bytes = new byte[str.length() / 8];
        for (int i = 0; i < str.length(); i += 8) {
            byte b = Byte.parseByte(str.substring(i, i + 8), 2);
            bytes[i / 8] = b;
        }
        return bytes;
    }

    private static String hexStringToBinaryString(String str) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < str.length(); i += 2) {
            String hexStr = str.substring(i, i + 2);
            int intVal = Integer.parseInt(hexStr, 16);
            String binaryStr = Integer.toBinaryString(intVal);
            int zeroNum = 8 - binaryStr.length();
            binaryStr = strLoop("0", zeroNum) + binaryStr;
            stringBuilder.append(binaryStr);
        }
        return stringBuilder.toString();
    }

    private static String strLoop(String str, Integer loop) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < loop; i++) {
            stringBuilder.append(str);
        }
        return stringBuilder.toString();
    }

    private static String toHexString(Byte num) {
        String hexStr = Integer.toHexString(num);
        if (hexStr.length() > 2) {
            hexStr = hexStr.substring(hexStr.length() - 2);
        }
        int zeroNum = 2 - hexStr.length();
        hexStr = strLoop("0", zeroNum) + hexStr;
        return hexStr;
    }

    private static String toHexString(Short num) {
        String hexStr = Integer.toHexString(num);
        if (hexStr.length() > 4) {
            hexStr = hexStr.substring(hexStr.length() - 4);
        }
        int zeroNum = 4 - hexStr.length();
        hexStr = strLoop("0", zeroNum) + hexStr;
        return hexStr;
    }

    private static String toHexString(Integer num) {
        String hexStr = Integer.toHexString(num);
        int zeroNum = 8 - hexStr.length();
        return strLoop("0", zeroNum) + hexStr;
    }

//    private static String toHexString(Float num) {
//        String hexStr = Integer.toHexString(Float.floatToIntBits(num));
//        int zeroNum = 8 - hexStr.length();
//        return strLoop("0", zeroNum) + hexStr;
//    }

    private static String toHexString(Double num) {
        String hexStr = Long.toHexString(Double.doubleToRawLongBits(num));
        int zeroNum = 16 - hexStr.length();
        return strLoop("0", zeroNum) + hexStr;
    }

    private static List<List<Short>> readTifRows(String tifPath) {
        gdal.AllRegister();
        Dataset dataset = gdal.Open(tifPath);
        int width = dataset.GetRasterXSize();
        int height = dataset.GetRasterYSize();
        Band band = dataset.GetRasterBand(1);

        List<List<Short>> rows = new ArrayList<>();
        for (int i = 0; i < height; i++) {
            short[] raster = new short[width];
            band.ReadRaster(0, i, width, 1, gdalconst.GDT_Int16, raster);
            List<Short> row = new ArrayList<>(width);
            for (short pixel : raster) {
                row.add(pixel);
            }
            rows.add(row);
        }

        return rows;
    }

    private static String rowToBinary(List<Short> row) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0, j = 1707, k = 3414; i < 1707; i++, j++, k++) {
            String tap0BinaryStr = hexStringToBinaryString(toHexString(row.get(i)));
            String tap1BinaryStr = hexStringToBinaryString(toHexString(row.get(j)));
            String tap2BinaryStr;
            if (!tap0BinaryStr.substring(0, 6).equals("000000")) {
                System.err.println(tap0BinaryStr);
            }
            if (k == 5120) {
                tap2BinaryStr = "0000000000000000";
            } else {
                tap2BinaryStr = hexStringToBinaryString(toHexString(row.get(k)));
            }
            stringBuilder.append(tap0BinaryStr.substring(6)).append(tap1BinaryStr.substring(6)).append(tap2BinaryStr.substring(6)).append("00");
        }
        return stringBuilder.toString();

//        for (int i = 0; i < row.size(); i++) {
//            String binaryStr = hexStringToBinaryString(toHexString(row.get(i)));
//            stringBuilder.append(binaryStr.substring(6));
//            if ((i + 1) % 3 == 0) {
//                stringBuilder.append("00");
//            }
//        }
//
//        int zeroNum = row.size() % 3 == 0 ? 0 : (3 - row.size() % 3) * 10 + 2;
//
//        stringBuilder.append(strLoop("0", zeroNum));
//
//        return stringBuilder.toString();
    }

    private static String readTifBinary(String tifPath) {
        gdal.AllRegister();
        Dataset dataset = gdal.Open(tifPath);
        int width = dataset.GetRasterXSize();
        int height = dataset.GetRasterYSize();
        Band band = dataset.GetRasterBand(1);

        short[] raster = new short[width * height];
        band.ReadRaster(0, 0, width, height, gdalconst.GDT_Int16, raster);

        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < raster.length; i++) {
            String binaryStr = hexStringToBinaryString(toHexString(raster[i]));
            stringBuilder.append(binaryStr.substring(6));
            if ((i + 1) % 3 == 0) {
                stringBuilder.append("00");
            }
        }

        int zeroNum = raster.length % 3 == 0 ? 0 : (3 - raster.length % 3) * 10 + 2;

        stringBuilder.append(strLoop("0", zeroNum));

        return stringBuilder.toString();
    }

}
