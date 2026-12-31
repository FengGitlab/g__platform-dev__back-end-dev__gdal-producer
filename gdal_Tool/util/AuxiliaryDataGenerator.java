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
import java.util.List;

public class AuxiliaryDataGenerator {

    public static void main(String[] args) {
        try {
            for (int i = 0; i < 2; i++) {
                generatePhaseTwo(
                        "C:\\Users\\chenh\\Desktop\\东方红\\GNSS.csv", "C:\\Users\\chenh\\Desktop\\东方红\\AOCS.csv",
                        "D:\\Result\\20180823\\推扫2条\\result_" + i + ".tif",
                        i,
                        "D:\\Result\\20180823\\推扫2条\\result_" + i + ".RAW");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void generatePhaseTwo(String gnssPath, String aocsPath, String tifPath, Integer index, String dstPath) throws IOException {

        List<List<String>> gnssCells = CsvReader.read(gnssPath, Charset.forName("GBK"));
        List<List<String>> aocsCells = CsvReader.read(aocsPath, Charset.forName("GBK"));

        List<String> gnssRow = gnssCells.get(2 + index);
        List<String> aocsRow = aocsCells.get(2 + index * 5);

        // 数据帧格式
        String frame1 = "EB90EB90"; // 同步头
        String frame2 = "EB90EB90"; // 同步头
        String frame3 = "50100000"; // 数据来源与格式
        String frame4 = "00001400"; // 帧计数与帧内行计数（5120行）
        String frame = frame1 + frame2 + frame3 + frame4;
        String frameBinary = hexStringToBinaryString(frame);

        // 相机辅助数据
        String camera1_4 = toHexString(Integer.parseInt(gnssRow.get(0))); // GPS秒信息
        String camera5 = "55"; // GPS秒信息更新状态
        String camera6 = "11"; // GPS同步
        String camera7_8 = "0000"; // 秒脉冲信号计数
        String camera9_10 = "0000"; // 毫秒计数
        String camera11_12 = "0000"; // 微秒计数
        String camera13_5120 = strLoop("00", 5108); // 填充0
        String camera = camera1_4 + camera5 + camera6 + camera7_8 + camera9_10 + camera11_12 + camera13_5120;
        String cameraBinary = hexStringToBinaryString(camera);

        // 1Hz轨道数据包
        String orbit1 = toHexString(Integer.parseInt(gnssRow.get(0))); // UTC累计秒整数
        String orbit2 = toHexString((int) (Double.parseDouble(gnssRow.get(6)) * 0.1)); // 卫星位置X方向
        String orbit3 = toHexString((int) (Double.parseDouble(gnssRow.get(7)) * 0.1));// 卫星位置Y方向
        String orbit4 = toHexString((int) (Double.parseDouble(gnssRow.get(8)) * 0.1)); // 卫星位置Z方向
        String orbit5 = toHexString((int) (Double.parseDouble(gnssRow.get(9)) * 0.01)); // 卫星速度X方向
        String orbit6 = toHexString((int) (Double.parseDouble(gnssRow.get(10)) * 0.01)); // 卫星速度Y方向
        String orbit7 = toHexString((int) (Double.parseDouble(gnssRow.get(11)) * 0.01)); // 卫星速度Z方向
        String orbit8 = toHexString((int) (Double.parseDouble(gnssRow.get(1)) * 0.1)); // 轨道半长轴
        String orbit9 = toHexString((int) (Double.parseDouble(gnssRow.get(2)) * 6E-30)); // 轨道偏心率
        String orbit10 = toHexString((int) (Double.parseDouble(gnssRow.get(3)) * Math.PI * 2E-30)); // 轨道倾角
        String orbit11 = toHexString((int) (Double.parseDouble(gnssRow.get(4)) * Math.PI * 2E-30)); // 升交点赤经
        String orbit12 = toHexString((int) (Double.parseDouble(gnssRow.get(5)) * Math.PI * 2E-30)); // 近地点角距
        String orbit13 = toHexString((int) (Double.parseDouble(gnssRow.get(6)) * Math.PI * 2E-30)); // 平近点角
        String orbit14 = "9C"; // 定位标记, 定轨数据类型, 定位类型
        String orbit15 = strLoop("00", 27);  // 填充0
        String orbit = orbit1 + orbit2 + orbit3 + orbit4 + orbit5 + orbit6 + orbit7 + orbit8 + orbit9 + orbit10 + orbit11 + orbit12 + orbit13 + orbit14 + orbit15;
        String orbitBinary = hexStringToBinaryString(orbit);

        // 5Hz姿态数据包
        String attitude1 = toHexString(Double.parseDouble(aocsRow.get(0)));  // 时间戳
        StringBuilder attitude2 = new StringBuilder(); // CCD1~10经度和纬度
        for (int i = 1; i <= 20; i++) {
            attitude2.append(toHexString((int) Double.parseDouble(aocsRow.get(i))));
        }
        String attitude3 = strLoop("00", 138); // 填充0
        String attitude4 = toHexString(Double.parseDouble(aocsRow.get(0))); // 姿态时间
        String attitude5 = strLoop("00", 104); // 填充0
        StringBuilder attitude6 = new StringBuilder(); // 周期内第1~5组姿态四元数
        StringBuilder attitude7 = new StringBuilder(); // 周期内第1~5组惯性姿态相对时间
        for (int i = 21; i <= 41; i += 5) {
            if (i > 21) {
                attitude7.append(toHexString((short) (Double.parseDouble(aocsRow.get(i)) - Double.parseDouble(aocsRow.get(0)))));
            }
            attitude6.append(toHexString((short) (Double.parseDouble(aocsRow.get(i + 1)))));
            attitude6.append(toHexString((short) (Double.parseDouble(aocsRow.get(i + 2)))));
            attitude6.append(toHexString((short) (Double.parseDouble(aocsRow.get(i + 3)))));
            attitude6.append(toHexString((short) (Double.parseDouble(aocsRow.get(i + 4)))));
        }
        String attitude = attitude1 + attitude2 + attitude3 + attitude4 + attitude5 + attitude6 + attitude7;
        String attitudeBinary = hexStringToBinaryString(attitude);

        String imageBinary = readTifBinary(tifPath);

        String totalBinary = frameBinary + cameraBinary + orbitBinary + attitudeBinary + imageBinary;

        DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(new File(dstPath)));

        for (int i = 0; i < totalBinary.length(); i += 8) {
            int j = Integer.parseInt(totalBinary.substring(i, i + 8), 2);
            dataOutputStream.write(j);
        }

        dataOutputStream.flush();
        dataOutputStream.close();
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

    private static String toHexString(Short num) {
        String hexStr = Integer.toHexString(num);
        if (num < 0) {
            hexStr = hexStr.substring(4, 8);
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

    private static String toHexString(Double num) {
        String hexStr = Long.toHexString(Double.doubleToRawLongBits(num));
        int zeroNum = 16 - hexStr.length();
        return strLoop("0", zeroNum) + hexStr;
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
