import os
import math
import numpy as np
from osgeo import gdal
import datetime

os.chdir("D:\\gdal_Tool")

File_Name = []

TIF_File = []


# 1-读取文件夹及其子文件的tif文件，提取tif文件路径
def Read_Content(File):
	for root, dirs, files in os.walk(File):

		for file in files:

			if os.path.splitext(file)[1] == '.tif':
				TIF_File.append(os.path.join(root, file))

				File_Name.append(file)


# 2-对tif文件进行RPC校正，使其具备坐标系统

def RPC_TIF():

	for x in range(525):
		In_File = TIF_File[x]
		Out_File = "D:\\Result\\" + "RPC_" + str(x + 1) + ".tif"

		os.system("gdalwarp.exe" + " " + "-rpc" + " " + In_File + " " + Out_File)


# 3-图像切片401446*401446
def Cuting():
	for x in range(525):
		In_File = "D:\\Result\\" + "Pixel_Same_" + str(x + 1) + ".tif"

		Out_File = "D:\\Result\\" + "Cuting_" + str(x + 1) + ".tif"

		in_ds = gdal.Open(In_File)

		X_Size = in_ds.RasterXSize

		Y_Size = in_ds.RasterYSize

		temp_X = int((X_Size - 1100) / 2)

		temp_Y = int((Y_Size - 1100) / 2)

		os.system(
			"gdal_translate.exe" + " " + "-srcwin" + " " + str(temp_X) + " " + str(
				temp_Y) + " " + "1100" + " " + "1100" + " " + In_File + " " + Out_File)


def Pixel_Same():
	for x in range(525):
		In_File = "D:\\Result\\" + "RPC_" + str(x + 1) + ".tif"

		Out_File = "D:\\Result\\" + "Pixel_Same_" + str(x + 1) + ".tif"

		in_ds = gdal.Open(In_File)

		geotransform = list(in_ds.GetGeoTransform())

		temp_x = 0.000035 / geotransform[1]

		temp_y = (- 0.000035) / geotransform[5]

		X_Size = in_ds.RasterXSize

		Y_Size = in_ds.RasterYSize

		in_band = in_ds.GetRasterBand(1)

		out_columns = int((X_Size / temp_x) + 1)

		out_rows = int((Y_Size / temp_y) + 1)

		# 行和列的大小  rows = 行==YSize    col = 列==XSize

		gtiff_driver = gdal.GetDriverByName('GTiff')

		out_ds = gtiff_driver.Create(Out_File, out_columns, out_rows, 1, 2)

		out_ds.SetProjection(in_ds.GetProjection())

		# 分别是X 和Y方向
		geotransform[1] *= temp_x  # Pixel_X   方向的分辨率

		geotransform[5] *= temp_y

		out_ds.SetGeoTransform(geotransform)

		data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

		out_band = out_ds.GetRasterBand(1)

		out_band.WriteArray(data)

		out_band.FlushCache()

		out_band.ComputeStatistics(False)

		out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

		print("图像重采样... 已完成 %d 个.." % (x + 1))

		del out_ds


#


# 4-图像坐标系统的重写x
def Write_Coord():
	for x in range(525):
		In_File_1 = "D:\\Result\\" + "Cuting_" + str(1) + ".tif"

		In_File = "D:\\Result\\" + "Cuting_" + str(x + 1) + ".tif"

		Out_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif"

		in_ds_1 = gdal.Open(In_File_1)

		geotransform_1 = list(in_ds_1.GetGeoTransform())

		in_ds = gdal.Open(In_File)

		X_Size = in_ds.RasterXSize

		Y_Size = in_ds.RasterYSize

		in_band = in_ds.GetRasterBand(1)

		out_columns = int(X_Size)

		out_rows = int(Y_Size)

		# 行和列的大小  rows = 行==YSize    col = 列==XSize

		gtiff_driver = gdal.GetDriverByName('GTiff')

		out_ds = gtiff_driver.Create(Out_File, out_columns, out_rows, 1, 2)

		out_ds.SetProjection(in_ds.GetProjection())

		geotransform = list(in_ds.GetGeoTransform())

		# 分别是X 和Y方向

		geotransform[0] = geotransform_1[0] + x * X_Size * geotransform[1]  # Pixel_X   方向的分辨率

		geotransform[3] = geotransform_1[3]

		out_ds.SetGeoTransform(geotransform)

		data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

		out_band = out_ds.GetRasterBand(1)

		out_band.WriteArray(data)

		out_band.FlushCache()

		out_band.ComputeStatistics(False)

		out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

		print("图像坐标系统重写... 已完成 %d 个.." % (x + 1))

		del out_ds


#  多个新tif文件的拼接
def Mosaic():
	File_Url_1 = ' '

	File_Url_2 = ' '

	File_Url_3 = ' '

	File_Url_4 = ' '

	File_Url_5 = ' '

	File_Url_6 = ' '

	File_Url_7 = ' '

	for x in range(75):
		in_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_1 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_1 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_1.tif")

	for x in range(75, 150, 1):
		in_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_2 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_2 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_2.tif")

	for x in range(150, 225, 1):
		in_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_3 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_3 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_3.tif")

	for x in range(225, 300, 1):
		in_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_4 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_4 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_4.tif")

	for x in range(300, 375, 1):
		in_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_5 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_5 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_5.tif")

	for x in range(375, 450, 1):
		in_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_6 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_6 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_6.tif")

	for x in range(450, 525, 1):
		in_File = "D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_7 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_7 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_7.tif")


def Mosaic_Write_coord():
	for x in range(7):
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

		# 行和列的大小  rows = 行==YSize    col = 列==XSize

		gtiff_driver = gdal.GetDriverByName('GTiff')

		out_ds = gtiff_driver.Create(Out_File, out_columns, out_rows, 1, 2)

		out_ds.SetProjection(in_ds.GetProjection())

		geotransform = list(in_ds.GetGeoTransform())

		# 分别是X 和Y方向

		geotransform[0] = geotransform_1[0]  # Pixel_X   方向的分辨率

		geotransform[3] = geotransform_1[3] + x * Y_Size * geotransform[5]

		out_ds.SetGeoTransform(geotransform)

		data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

		out_band = out_ds.GetRasterBand(1)

		out_band.WriteArray(data)

		out_band.FlushCache()

		out_band.ComputeStatistics(False)

		out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

		del out_ds


def All_Mosaic():
	File_Url_All = " "

	Result = "D:\\Result\\Ring_Data.tif"

	for x in range(7):
		in_File = "D:\\Result\\Result_mosaic_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_All += in_File

	os.system("python" + " " + "gdal_merge.py" + " " + File_Url_All + " " + "-o" + " " + Result)


def Cuting_5120():
	num = 0
	for x in range(5):
		In_File = "D:\\Result\\Ring_Data.tif"

		Out_File = "D:\\Ring_Data_Tile\\Ring_Data_Tile" + str(x + 1) + ".tif"

		temp_X = str(num)

		temp_Y = 0

		Size_X = "5120"

		Size_Y = "5120"

		os.system(
			"gdal_translate.exe" + " " + "-srcwin" + " " + temp_X + " " + str(
				temp_Y) + " " + Size_X + " " + Size_Y + " " + In_File + " " + Out_File)

		num += 5120


def Delte_Data():
	for x in range(525):
		os.remove("D:\\Result\\" + "RPC_" + str(x + 1) + ".tif")

		os.remove("D:\\Result\\" + "Pixel_Same_" + str(x + 1) + ".tif")

		os.remove("D:\\Result\\" + "Cuting_" + str(x + 1) + ".tif")

		os.remove("D:\\Result\\" + "Write_Coord_" + str(x + 1) + ".tif")

	for x in range(7):

		os.remove("D:\\Result\\Result_mosaic_" + str(x + 1) + ".tif")
		
		os.remove("D:\\Result\\Result_mosaic_Coord_" + str(x + 1) + ".tif")


def Sum_Tool():
	os.system("python" + " " + "Ring_Sum_Tools.py")


Read_Content("D:\\7.19\\")

RPC_TIF()
#
Pixel_Same()

Cuting()

Write_Coord()

Mosaic()

Mosaic_Write_coord()

All_Mosaic()

Delte_Data()

Sum_Tool()
