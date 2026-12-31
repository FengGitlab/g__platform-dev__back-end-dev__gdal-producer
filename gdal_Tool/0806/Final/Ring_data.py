import os
import math
import numpy as np
from osgeo import gdal
import datetime

os.chdir("D:\\gdal_Tool")


R = 6371004

H = 500000

pi = math.pi

X_pixel = []

Y_pixel = []

Dis = []

num_pixel = []

step = np.arange(25.1, 45.1, 0.1)

os.chdir("D:\\gdal_Tool")

srcwin = '-srcwin'

null = ' '

gdal_translate = 'gdal_translate'

python = 'python'

gdal_merge = 'gdal_merge.py'

File_1 = []

File_2 = []

File_3 = ['Result_mosaic_1', 'Result_mosaic_2', 'Result_mosaic_3', 'Result_mosaic_4',
          'Result_mosaic_5', 'Result_mosaic_6', 'Result_mosaic_7', 'Result_mosaic_8',
          'Result_mosaic_9', 'Result_mosaic_10', 'Result_mosaic_11', 'Result_mosaic_12', 'Result_mosaic_13']


def File(File):
    for root, dirs, files in os.walk(File):
        for file in files:
            if os.path.splitext(file)[1] == '.tif':
                File_1.append(os.path.join(root, file))
                File_2.append(file)


def Woord_1():
    for x in range(len(File_1)):
        In_File = File_1[x]
        Out_File = "D:\\Result\\" + "Woord_1_" + str(x + 1) + ".tif"
        os.system("gdalwarp.exe" + " " + "-rpc" +
                  " " + In_File + " " + Out_File)


def Cuting_1():
    for x in range(len(File_1)):
        In_File = "D:\\Result\\" + "Sampling_1_" + str(x + 1) + ".tif"

        Out_File = "D:\\Result\\" + "Cuting_1_" + str(x + 1) + ".tif"

        in_ds = gdal.Open(In_File)

        X_Size = in_ds.RasterXSize

        Y_Size = in_ds.RasterYSize

        temp_X = int((X_Size - 1100) / 2)

        temp_Y = int((Y_Size - 1100) / 2)

        os.system(
            "gdal_translate.exe" + " " + "-srcwin" + " " + str(temp_X) + " " + str(
                temp_Y) + " " + "1100" + " " + "1100" + " " + In_File + " " + Out_File)


def Sampling_1():
    for x in range(len(File_1)):
        In_File = "D:\\Result\\" + "Woord_1_" + str(x + 1) + ".tif"

        Out_File = "D:\\Result\\" + "Sampling_1_" + str(x + 1) + ".tif"

        in_ds = gdal.Open(In_File)

        geotransform = list(in_ds.GetGeoTransform())

        temp_x = 0.000035 / geotransform[1]

        temp_y = (- 0.000035) / geotransform[5]

        X_Size = in_ds.RasterXSize

        Y_Size = in_ds.RasterYSize

        in_band = in_ds.GetRasterBand(1)

        out_columns = int((X_Size / temp_x) + 1)

        out_rows = int((Y_Size / temp_y) + 1)

        gtiff_driver = gdal.GetDriverByName('GTiff')

        out_ds = gtiff_driver.Create(Out_File, out_columns, out_rows, 1, 2)

        out_ds.SetProjection(in_ds.GetProjection())

        geotransform[1] *= temp_x

        geotransform[5] *= temp_y

        out_ds.SetGeoTransform(geotransform)

        data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

        out_band = out_ds.GetRasterBand(1)

        out_band.WriteArray(data)

        out_band.FlushCache()

        out_band.ComputeStatistics(False)

        out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

        del out_ds


def Woord_2():
    for x in range(len(File_1)):
        In_File_1 = "D:\\Result\\" + "Cuting_1_" + str(1) + ".tif"

        In_File = "D:\\Result\\" + "Cuting_1_" + str(x + 1) + ".tif"

        Out_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif"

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


#  多个新tif文件的拼接
def Mosaic_1():
    File_Url_1 = ' '

    File_Url_2 = ' '

    File_Url_3 = ' '

    File_Url_4 = ' '

    File_Url_5 = ' '

    File_Url_6 = ' '

    File_Url_7 = ' '

    in_files = ""
    #out_files = ""
    count = 1
    for x in range(0, 255):
        in_file = "D:\\Result\\Woord_2_{}.tif".format(x)
        in_files += in_file + " "

        if (x > 0 and x % 20 == 0 and x != 254) or x == 254:
            out_file = "D:\\Result\\Result_mosaic_{}.tif".format(count)
    #        out_files += out_file + " "
            os.system("python" + " " + "gdal_merge.py" + " " +
                      in_files + " " + "-o" + " " + out_file)
            in_files = ""
            File_3.append(out_file)
            count += 1

    # os.system("python" + " " + "gdal_merge.py" + " " +
   #           out_files + " " + "-o" + " " + Result)

    # for x in range(75):
    #    in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '
#
    #    File_Url_1 += in_File
#
    # os.system(
    #    "python" + " " + "gdal_merge.py" + " " + File_Url_1 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_1.tif")
#
    # for x in range(75, 150, 1):
    #    in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '
#
    #    File_Url_2 += in_File
#
    # os.system(
    #    "python" + " " + "gdal_merge.py" + " " + File_Url_2 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_2.tif")
#
    # for x in range(150, 225, 1):
    #    in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '
#
    #    File_Url_3 += in_File
#
    # os.system(
    #    "python" + " " + "gdal_merge.py" + " " + File_Url_3 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_3.tif")
#
    # for x in range(225, 300, 1):
    #    in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '
#
    #    File_Url_4 += in_File
#
    # os.system(
    #    "python" + " " + "gdal_merge.py" + " " + File_Url_4 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_4.tif")
#
    # for x in range(300, 375, 1):
    #    in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '
#
    #    File_Url_5 += in_File
#
    # os.system(
    #    "python" + " " + "gdal_merge.py" + " " + File_Url_5 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_5.tif")
#
    # for x in range(375, 450, 1):
    #    in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '
#
    #    File_Url_6 += in_File
#
    # os.system(
    #    "python" + " " + "gdal_merge.py" + " " + File_Url_6 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_6.tif")
#
    # for x in range(450, len(File_1), 1):
    #    in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '
#
    #    File_Url_7 += in_File
#
    # os.system(
    #    "python" + " " + "gdal_merge.py" + " " + File_Url_7 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_7.tif")


def Woord_3():
    for x in range(len(File_3)):
        In_File_1 = "D:\\Result\\Result_mosaic_1.tif"

        In_File = "D:\\Result\\Result_mosaic_" + str(x + 1) + ".tif"

        Out_File = "D:\\Result\\Result_mosaic_Coord_" + str(x + 1) + ".tif"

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

        geotransform[0] = geotransform_1[0]

        geotransform[3] = geotransform_1[3] + x * Y_Size * geotransform[5]

        out_ds.SetGeoTransform(geotransform)

        data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

        out_band = out_ds.GetRasterBand(1)

        out_band.WriteArray(data)

        out_band.FlushCache()

        out_band.ComputeStatistics(False)

        out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

        del out_ds


def Mosaic_2():
    File_Url_All = " "

    Result = "D:\\Result\\Ring_Data.tif"

    for x in range(len(File_3)):
        in_File = "D:\\Result\\Result_mosaic_Coord_" + \
            str(x + 1) + ".tif" + ' '

        File_Url_All += in_File

    os.system("python" + " " + "gdal_merge.py" + " " +
              File_Url_All + " " + "-o" + " " + Result)


def Delte_Data():
    for x in range(len(File_1)):
        os.remove("D:\\Result\\" + "Woord_1_" + str(x + 1) + ".tif")

        os.remove("D:\\Result\\" + "Sampling_" + str(x + 1) + ".tif")

        os.remove("D:\\Result\\" + "Cuting_1_" + str(x + 1) + ".tif")

        os.remove("D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif")

    for x in range(len(File_1)):
        os.remove("D:\\Result\\Result_mosaic_" + str(x + 1) + ".tif")

        os.remove("D:\\Result\\Result_mosaic_Coord_" + str(x + 1) + ".tif")


def Part_1():
    File("D:\\Data\\east-red")

    # Woord_1()
    #
    # Sampling_1()

    # Cuting_1()

    # Woord_2()

    # Mosaic_1()

    #Woord_3()

    #Mosaic_2()

    # Delte_Data()

    Part_2()


def Resolution_Calculation():
    for angle_0 in range(len(step)):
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

    num_pixel.append(int(1092/3.5))

    for x in range(1, len(step)):
        number = int(Dis[x] - Dis[x - 1])

        num_pixel.append(int(number/3.5))


def Right_Cutting():
    X_num = 1

    begin = 0

    for x in range(len(step)):
        Num = str(X_num)

        In_File = "D:\\Result\\Ring_Data.tif"

        Out_File = "D:\\Result\\" + 'Right_' + Num + ".tif"

        in_ds = gdal.Open(In_File)

        Y_Size = in_ds.RasterYSize

        begin_X = str(begin)

        begin_Y = '0'

        Size_X = str(num_pixel[x])

        Size_Y = str(Y_Size)

        os.system(
            gdal_translate + null + srcwin + null + begin_X + null + begin_Y + null + Size_X + null + Size_Y + null + In_File + null + Out_File)

        begin += num_pixel[x]

        X_num += 1


def Right_Sampling():
    for x in range(len(step)):
        pram = str(x + 1)

        inFile = "D:\\Result\\Right_" + pram + ".tif"

        outFile = "D:\\Result\\R_" + pram + ".tif"

        in_ds = gdal.Open(inFile)

        Y_Size = in_ds.RasterYSize

        Num_X = X_pixel[x]

        Num_Y = Y_pixel[x]

        in_band = in_ds.GetRasterBand(1)

        out_columns = int((num_pixel[x] / Num_X)+1)

        out_rows = int((Y_Size / Num_Y)+1)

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


def Right_Mosaic():
    Result = "D:\\Result\\Result.tif"
    File_Url_1 = ' '

    File_Url_2 = ' '

    Out_File_1 = "D:\\Result\\Res_1.tif"

    Out_File_2 = "D:\\Result\\Res_2.tif"

    for x in range(1, 100, 1):
        in_File = "D:\\Result\\R_" + str(x) + ".tif" + ' '

        File_Url_1 += in_File

    os.system(python + null + gdal_merge + null +
              File_Url_1 + "-o" + null + Out_File_1)

    print("X方向-图像拼接... 已完成 100 个..")

    for x in range(100, 201, 1):
        in_File = "D:\\Result\\R_" + str(x) + ".tif" + ' '

        File_Url_2 += in_File

    os.system(python + null + gdal_merge + null +
              File_Url_2 + "-o" + null + Out_File_2)

    print("X方向-图像拼接... 已完成 200 个..")

    os.system(
        python + null + gdal_merge + null + Out_File_1 + null + Out_File_2 + null + "-o" + null + Result)

    print("X方向-图像拼接... 已完成全部..")


def Delte_All():
    os.remove("D:\\Result\\Res_1.tif")

    os.remove("D:\\Result\\Res_2.tif")

    for x in range(200):
        os.remove("D:\\Result\\R_" + str(x+1) + ".tif")

        os.remove("D:\\Result\\" + 'Right_' + str(x+1) + ".tif")


def Part_2():

    Resolution_Calculation()

    Right_Cutting()

    Right_Sampling()

    Right_Mosaic()

    # Delte_All()


if __name__ == '__main__':

    Part_1()
