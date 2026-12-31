import xml.dom.minidom
import os
import math
import numpy as np
from osgeo import gdal
import datetime
import sys

os.chdir("D:\\gdal_Tool")

File_1 = []

File_2 = []

srcwin = '-srcwin'

null = ' '

gdal_translate = 'gdal_translate'

R = 6371004

H = 500000

pi = math.pi

X_pixel = []

Y_pixel = []

Dis = []

num_pixel = []

step = np.arange(0.1, 45.1, 0.1)

python = 'python'

gdal_merge = 'gdal_merge.py'


def File(File):
    for root, dirs, files in os.walk(File):

        for file in files:

            if os.path.splitext(file)[1] == '.tif':
                File_1.append(os.path.join(root, file))

                File_2.append(file)


def Woord_1():
    if len(File_1) < 255:

        print("文件数量少于约定数目，请检查...")

    else:

        for x in range(255):
            In_File = File_1[x]

            Out_File = "D:\\Result\\Woord_1_" + str(x) + ".tif"

            os.system("gdalwarp.exe" + " " + "-rpc" +
                      " " + In_File + " " + Out_File)


def Cuting_1():
    for x in range(255):
        In_File = "D:\\Result\\Sampling_1_" + str(x) + ".tif"

        Out_File = "D:\\Result\\Cuting_1_" + str(x) + ".tif"

        in_ds = gdal.Open(In_File)

        X_Size = in_ds.RasterXSize

        Y_Size = in_ds.RasterYSize

        temp_X = int((X_Size - 4096) / 2)

        temp_Y = int((Y_Size - 4096) / 2)

        os.system(
            "gdal_translate.exe" + " " + "-srcwin" + " " + str(temp_X) + " " + str(
                temp_Y) + " " + "4096" + " " + "4096" + " " + In_File + " " + Out_File)


def Sampling_1():
    for x in range(255):
        In_File = "D:\\Result\\Woord_1_" + str(x) + ".tif"

        Out_File = "D:\\Result\\Sampling_1_" + str(x) + ".tif"

        in_ds = gdal.Open(In_File)

        geotransform = list(in_ds.GetGeoTransform())

        temp = 0.00001 / geotransform[1]

        X_Size = in_ds.RasterXSize

        Y_Size = in_ds.RasterYSize

        in_band = in_ds.GetRasterBand(1)

        out_columns = int((X_Size / temp) + 1)

        out_rows = int((Y_Size / temp) + 1)

        gtiff_driver = gdal.GetDriverByName('GTiff')

        out_ds = gtiff_driver.Create(Out_File, out_columns, out_rows, 1, 2)

        out_ds.SetProjection(in_ds.GetProjection())

        geotransform[1] *= temp

        geotransform[5] *= temp

        out_ds.SetGeoTransform(geotransform)

        data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

        out_band = out_ds.GetRasterBand(1)

        out_band.WriteArray(data)

        out_band.FlushCache()

        out_band.ComputeStatistics(False)

        out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

        del out_ds


def Woord_2():
    for x in range(255):
        In_File_1 = "D:\\Result\\Cuting_1_" + str(0) + ".tif"

        In_File = "D:\\Result\\Cuting_1_" + str(x) + ".tif"

        Out_File = "D:\\Result\\Woord_2_" + str(x) + ".tif"

        in_ds_1 = gdal.Open(In_File_1)

        geotransform_1 = list(in_ds_1.GetGeoTransform())

        in_ds = gdal.Open(In_File)

        X_Size = in_ds.RasterXSize

        Y_Size = in_ds.RasterYSize

        in_band = in_ds.GetRasterBand(1)

        out_columns = int(X_Size)

        out_rows = int(Y_Size)

        gtiff_driver = gdal.GetDriverByName('GTiff')

        out_ds = gtiff_driver.Create(Out_File, out_columns, out_rows, 1, 2)

        out_ds.SetProjection(in_ds.GetProjection())

        geotransform = list(in_ds.GetGeoTransform())

        geotransform[0] = geotransform_1[0] + x * X_Size * geotransform[1]

        geotransform[3] = geotransform_1[3]

        out_ds.SetGeoTransform(geotransform)

        data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

        out_band = out_ds.GetRasterBand(1)

        out_band.WriteArray(data)

        out_band.FlushCache()

        out_band.ComputeStatistics(False)

        out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

        del out_ds


def Mosaic_1():
    File_Url_1 = ' '

    File_Url_2 = ' '

    File_Url_3 = ' '

    File_Url_4 = ' '

    File_Url_5 = ' '

    Result_1 = "D:\\Result\\Original_1.tif"

    Result_2 = "D:\\Result\\Original_2.tif"

    Result_3 = "D:\\Result\\Original_3.tif"

    Result_4 = "D:\\Result\\Original_4.tif"

    Result_5 = "D:\\Result\\Original_5.tif"

    Result = "D:\\Result\\Original.tif"

    in_files = ""
    out_files = ""
    for x in range(0, 255):
        in_file = "D:\\Result\\Woord_2_{}.tif".format(x)
        in_files += in_file + " "

        if (x > 0 and x % 20 == 0 and x != 254) or x == 254:
            out_file = "D:\\Result\\Original_{}.tif".format(x)
            out_files += out_file + " "
            os.system("python" + " " + "gdal_merge.py" + " " +
                      in_files + " " + "-o" + " " + out_file)
            in_files = ""

    os.system("python" + " " + "gdal_merge.py" + " " +
              out_files + " " + "-o" + " " + Result)

    # for x in range(0, 50, 1):
    #     in_File = "D:\\Result\\Woord_2_" + str(x) + ".tif" + " "
    #     File_Url_1 += in_File

    # os.system("python" + " " + "gdal_merge.py" + " " + File_Url_1 + " " + "-o" + " " + Result_1)

    # for x in range(50, 100, 1):
    #     in_File = "D:\\Result\\Woord_2_" + str(x) + ".tif" + " "
    #     File_Url_2 += in_File

    # os.system("python" + " " + "gdal_merge.py" + " " + File_Url_2 + " " + "-o" + " " + Result_2)

    # for x in range(100, 150, 1):
    #     in_File = "D:\\Result\\Woord_2_" + str(x) + ".tif" + " "
    #     File_Url_3 += in_File

    # os.system("python" + " " + "gdal_merge.py" + " " + File_Url_3 + " " + "-o" + " " + Result_3)

    # for x in range(150, 200, 1):
    #     in_File = "D:\\Result\\Woord_2_" + str(x) + ".tif" + " "
    #     File_Url_4 += in_File

    # os.system("python" + " " + "gdal_merge.py" + " " + File_Url_4 + " " + "-o" + " " + Result_4)

    # for x in range(200, 255, 1):
    #     in_File = "D:\\Result\\Woord_2_" + str(x) + ".tif" + " "
    #     File_Url_5 += in_File

    # os.system("python" + " " + "gdal_merge.py" + " " + File_Url_5 + " " + "-o" + " " + Result_5)

    #   + Result_2" " + Result_3 + " " + Result_4 + " " + Result_5 +

    # print("python" + " " + "gdal_merge.py" + " " + File_Url_5 + " " + "-o" + " " + Result_5)
    # print("++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++")
    # print("python" + " " + "gdal_merge.py" + " " + Result_1 + " " + "-o" + " " + Result)
    # os.system("python" + " " + "gdal_merge.py" + " " + Result_1 +
    #           " " + Result_2 + " " + "-o" + " " + Result)

    # print(python + " " + "gdal_merge.py" + " " + Result_1 +
    # " " + Result_2 + " " + "-o" + " " + Result)

    # print("python" + " " + "gdal_merge.py" + " " + Result_1 + " " + Result_2 + " " + Result_3 + " " + Result_4 + " " + Result_5 + " " + "-o" + " " + Result)


def Delte_All():
    for x in range(255):
        os.remove("D:\\Result\\Woord_1_" + str(x) + ".tif")

        os.remove("D:\\Result\\Woord_2_" + str(x) + ".tif")

        os.remove("D:\\Result\\Cuting_1_" + str(x) + ".tif")

        os.remove("D:\\Result\\Sampling_1_" + str(x) + ".tif")

    os.remove("D:\\Result\\Original_1.tif")

    os.remove("D:\\Result\\Original_2.tif")

    os.remove("D:\\Result\\Original_3.tif")

    os.remove("D:\\Result\\Original_4.tif")
    #
    os.remove("D:\\Result\\Original_5.tif")


def Part_1():
    File("\\\\192.168.1.24\\weixindashuju_gongxiang\\临时共享盘\\0814")

    if len(File_1) < 255:

        print("文件数量少于约定数目，请检查...")

    else:

        Woord_1()

        Sampling_1()

        Cuting_1()

        Woord_2()

        Mosaic_1()

        # Delte_All()

        Part_2()


def Left_Preprocessing():
    In_File = "D:\\Result\\Original.tif"

    Result_File_Left = 'D:\\Result\\Meta_Data_Left.tif'

    os.system(
        gdal_translate + null + srcwin + null + "0" + null + "0" + null + "521952" + null + str(4096) + null + In_File + null + Result_File_Left)


def Right_Preprocessing():
    In_File = "D:\\Result\\Original.tif"

    Result_File_Right = 'D:\\Result\\Meta_Data_Right.tif'

    os.system(
        gdal_translate + null + srcwin + null + "521952" + null + "0" + null + "521952" + null + str(4096) + null + In_File + null + Result_File_Right)


def Resolution_Calculation():
    for angle_0 in range(450):
        angle = step[angle_0]

        IFOV = 2 * math.pow(10, -6)

        S_0 = H + R

        a = (H + R) / R

        a_0 = angle * pi / 180

        a_1 = a_0 + IFOV

        f = 3.5

        b_0 = math.sqrt(1 - a * a * math.sin(a_0) * math.sin(a_0))

        p0 = math.asin((a * math.cos(a_0) - b_0) * math.sin(a_0))

        L_c = math.sqrt(S_0 * S_0 + R * R - 2 * S_0 * R * math.cos(p0))

        b_1 = math.sqrt(1 - a * a * math.sin(a_1) * math.sin(a_1))

        p1 = math.asin((a * math.cos(a_0) - b_0) * math.sin(a_0))

        p2 = math.asin((a * math.cos(a_1) - b_1) * math.sin(a_1))

        GSD_Y = L_c * IFOV

        GSD_X = R * (p2 - p1)

        D_X = int(p0 * R)

        X_pixel.append(GSD_X)

        Y_pixel.append(GSD_Y)

        Dis.append(D_X)

    first = int(Dis[0])

    num_pixel.append(first)

    for x in range(1, 450):
        number = int(Dis[x] - Dis[x - 1])

        num_pixel.append(number)


def Right_Cutting():
    X_num = 1

    begin = 0

    for x in range(450):
        Num = str(X_num)

        In_File = 'D:\\Result\\Meta_Data_Right.tif'

        Out_File = "D:\\Result\\Right_Cutting_" + Num + ".tif"

        begin_X = str(begin)

        begin_Y = '0'

        Size_X = str(num_pixel[x])

        Size_Y = str(4096)

        os.system(
            gdal_translate + null + srcwin + null + begin_X + null + begin_Y + null + Size_X + null + Size_Y + null + In_File + null + Out_File)

        begin += num_pixel[x]

        X_num += 1


def Delte_Right():
    os.remove('D:\\Result\\Meta_Data_Right.tif')

    for x in range(450):
        pram = str(x + 1)
        os.remove("D:\\Result\\Right_Cutting_" + pram + ".tif")

    for x in range(450):
        pram = str(x + 1)
        os.remove("D:\\Result\\Right_Sampling_" + pram + ".tif")

    os.remove("D:\\Result\\R_1.tif")

    os.remove("D:\\Result\\R_2.tif")

    os.remove("D:\\Result\\R_3.tif")


def Left_Cutting():
    begin = 0

    Y_num = 450

    for y in range(450):
        Num = str(Y_num)

        In_File = 'D:\\Result\\Meta_Data_Left.tif'

        Out_File = "D:\\Result\\Left_Cutting_" + Num + ".tif"

        in_ds = gdal.Open(In_File)

        begin_X = str(begin)

        begin_Y = '0'

        Size_X = str(num_pixel[449 - y])

        Size_Y = str(4096)

        os.system(
            gdal_translate + null + srcwin + null + begin_X + null + begin_Y + null + Size_X + null + Size_Y + null + In_File + null + Out_File)

        begin += num_pixel[449 - y]

        Y_num -= 1


def Delte_Left():
    os.remove('D:\\Result\\Meta_Data_Left.tif')

    for x in range(450):
        pram = str(x + 1)

        os.remove("D:\\Result\\Left_Cutting_" + pram + ".tif")

    for x in range(450):
        pram = str(x + 1)
        os.remove("D:\\Result\\Left_Sampling_" + pram + ".tif")

    os.remove("D:\\Result\\L_1.tif")

    os.remove("D:\\Result\\L_2.tif")

    os.remove("D:\\Result\\L_3.tif")

    os.remove("D:\\Result\\Result_Left_Merge.tif")

    os.remove("D:\\Result\\Result_Right_Merge.tif")


def Right_Sampling():
    for x in range(450):
        pram = str(x + 1)

        inFile = "D:\\Result\\Right_Cutting_" + pram + ".tif"

        outFile = "D:\\Result\\Right_Sampling_" + pram + ".tif"

        in_ds = gdal.Open(inFile)

        Y_Size = in_ds.RasterYSize

        Num_X = X_pixel[x]

        Num_Y = Y_pixel[x]

        in_band = in_ds.GetRasterBand(1)

        out_columns = int((num_pixel[x] / Num_X) + 1)

        out_rows = int((Y_Size / Num_Y) + 1)

        gtiff_driver = gdal.GetDriverByName('GTiff')

        out_ds = gtiff_driver.Create(outFile, out_columns, out_rows, 1, 2)

        out_ds.SetProjection(in_ds.GetProjection())

        geotransform = list(in_ds.GetGeoTransform())

        geotransform[1] *= Num_X

        geotransform[5] *= Num_Y

        out_ds.SetGeoTransform(geotransform)

        data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

        out_band = out_ds.GetRasterBand(1)

        out_band.WriteArray(data)

        out_band.FlushCache()

        out_band.ComputeStatistics(False)

        out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

        del out_ds


def Left_Sampling():
    for x in range(450):
        pram = str(x + 1)

        inFile = "D:\\Result\\Left_Cutting_" + pram + ".tif"

        outFile = "D:\\Result\\Left_Sampling_" + pram + ".tif"

        in_ds = gdal.Open(inFile)

        Y_Size = in_ds.RasterYSize

        Num_X = X_pixel[x]

        Num_Y = Y_pixel[x]

        in_band = in_ds.GetRasterBand(1)

        out_columns = int((num_pixel[x] / Num_X) + 1)

        out_rows = int((Y_Size / Num_Y) + 1)

        gtiff_driver = gdal.GetDriverByName('GTiff')

        out_ds = gtiff_driver.Create(outFile, out_columns, out_rows, 1, 2)

        out_ds.SetProjection(in_ds.GetProjection())

        geotransform = list(in_ds.GetGeoTransform())

        geotransform[1] *= Num_X

        geotransform[5] *= Num_Y

        out_ds.SetGeoTransform(geotransform)

        data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

        out_band = out_ds.GetRasterBand(1)

        out_band.WriteArray(data)

        out_band.FlushCache()

        out_band.ComputeStatistics(False)

        out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

        del out_ds


def Left_Mosaic():
    Result = "D:\\Result\\Result_Left_Merge.tif"

    # in_files = ""
    # for x in range(1, 451, 1):
    #     in_file = "D:\\Result\\Left_Sampling_{}.tif".format(x)
    #     in_files += in_file + " "

    # os.system(
    #     python + null + gdal_merge + null + in_files + null + "-o" + null + Result_1)

    in_files = ""
    out_files = ""
    for x in range(1, 451):
        in_file = "D:\\Result\\Left_Sampling_{}.tif".format(x)
        in_files += in_file + " "

        if (x > 0 and x % 20 == 0 and x != 450) or x == 450:
            out_file = "D:\\Result\\L_{}.tif".format(x)
            out_files += out_file + " "
            os.system("python" + " " + "gdal_merge.py" + " " +
                      in_files + " " + "-o" + " " + out_file)
            in_files = ""

    os.system("python" + " " + "gdal_merge.py" + " " +
              out_files + " " + "-o" + " " + Result)

    # File_Url_1 = ' '

    # File_Url_2 = ' '

    # File_Url_3 = ' '

    # Out_File_1 = "D:\\Result\\L_1.tif"

    # Out_File_2 = "D:\\Result\\L_2.tif"

    # Out_File_3 = "D:\\Result\\L_3.tif"

    # for x in range(1, 150, 1):
    #     in_File = "D:\\Result\\Left_Sampling_" + str(x) + ".tif" + ' '

    #     File_Url_1 += in_File

    # os.system(python + null + gdal_merge + null +
    #           File_Url_1 + "-o" + null + Out_File_1)

    # for x in range(150, 300, 1):
    #     in_File = "D:\\Result\\Left_Sampling_" + str(x) + ".tif" + ' '

    #     File_Url_2 += in_File

    # os.system(python + null + gdal_merge + null +
    #           File_Url_2 + "-o" + null + Out_File_2)

    # for x in range(300, 451, 1):
    #     in_File = "D:\\Result\\Left_Sampling_" + str(x) + ".tif" + ' '

    #     File_Url_3 += in_File

    # os.system(python + null + gdal_merge + null +
    #           File_Url_3 + "-o" + null + Out_File_3)

    # os.system(
    #     python + null + gdal_merge + null + Out_File_1 + null + Out_File_2 + null + Out_File_3 + null + "-o" + null + Result_1)


def Right_Mosaic():
    Result = "D:\\Result\\Result_Right_Merge.tif"

    # out_files = ""
    # in_files = ""
    # for x in range(1, 451):

    #   in_file = "D:\\Result\\Right_Sampling_{}.tif".format(x)
    #   in_files += in_file + " "

    #   # File_Url_3 += in_File

    # os.system(python + null + gdal_merge + null + in_files + null + "-o" + null + Result_2)
    in_files = ""
    out_files = ""
    for x in range(1, 451):
        in_file = "D:\\Result\\Right_Sampling_{}.tif".format(x)
        in_files += in_file + " "

        if (x > 0 and x % 20 == 0 and x != 450) or x == 450:
            out_file = "D:\\Result\\R_{}.tif".format(x)
            out_files += out_file + " "
            os.system("python" + " " + "gdal_merge.py" + " " +
                      in_files + " " + "-o" + " " + out_file)
            in_files = ""

    os.system("python" + " " + "gdal_merge.py" + " " +
              out_files + " " + "-o" + " " + Result)

    # File_Url_1 = ' '

    # File_Url_2 = ' '

    # File_Url_3 = ' '

    # Out_File_1 = "D:\\Result\\R_1.tif"

    # Out_File_2 = "D:\\Result\\R_2.tif"

    # Out_File_3 = "D:\\Result\\R_3.tif"

    # for x in range(1, 150, 1):
    #     in_File = "D:\\Result\\Right_Sampling_" + str(x) + ".tif" + ' '

    #     File_Url_1 += in_File

    # os.system(python + null + gdal_merge + null +
    #           File_Url_1 + "-o" + null + Out_File_1)

    # for x in range(150, 300, 1):
    #     in_File = "D:\\Result\\Right_Sampling_" + str(x) + ".tif" + ' '

    #     File_Url_2 += in_File

    # os.system(python + null + gdal_merge + null +
    #           File_Url_2 + "-o" + null + Out_File_2)

    # for x in range(300, 451, 1):
    #     in_File = "D:\\Result\\Right_Sampling_" + str(x) + ".tif" + ' '

    #     File_Url_3 += in_File

    # os.system(python + null + gdal_merge + null +
    #           File_Url_3 + "-o" + null + Out_File_3)

    # os.system(
    #     python + null + gdal_merge + null + Out_File_1 + null + Out_File_2 + null + Out_File_3 + null + "-o" + null + Result_2)


def All_Mosaic():
    Result_1 = "D:\\Result\\Result_Left_Merge.tif"

    Result_2 = "D:\\Result\\Result_Right_Merge.tif"

    Result_3 = "D:\\Result\\Result_Merge.tif"

    os.system(
        python + null + gdal_merge + null + Result_1 + null + Result_2 + null + "-o" + null + Result_3)


def Image_cutting():
    begin = 0

    for x in range(254):
        Num = str(x + 1)

        begin_X = str(begin)

        begin_Y = '0'

        Size_X = '4096'

        Size_Y = '4096'

        In_File = "D:\\Result\\Result_Merge.tif"

        Out_File = "D:\\Tile\\Result_" + Num + ".tif"

        os.system(
            gdal_translate + null + srcwin + null + begin_X + null + begin_Y + null + Size_X + null + Size_Y + null + In_File + null + Out_File)

        begin += 4096


def Part_2():
    Left_Preprocessing()

    Right_Preprocessing()

    Resolution_Calculation()

    Left_Cutting()

    Right_Cutting()

    Right_Sampling()

    Left_Sampling()

    Left_Mosaic()

    Right_Mosaic()

    All_Mosaic()

    Image_cutting()

    # Delte_Left()

    # Delte_Right()


if __name__ == '__main__':

    Part_1()
