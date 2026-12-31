import os
import math
import numpy as np
from osgeo import gdal

os.chdir("D:\\gdal_Tool")

File_1 = []

File_2 = []


def File(File):
	for root, dirs, files in os.walk(File):

		for file in files:

			if os.path.splitext(file)[1] == '.tif':
				File_1.append(os.path.join(root, file))

				File_2.append(file)


def Woord_1():
	for x in range(50):
		In_File = File_1[x]

		Out_File = "D:\\Result\\" + "Woord_1_" + str(x + 1) + ".tif"

		os.system("gdalwarp.exe" + " " + "-rpc" + " " + In_File + " " + Out_File)


def Cuting_1():
	for x in range(50):
		In_File = "D:\\Result\\" + "Sampling_1_" + str(x + 1) + ".tif"

		Out_File = "D:\\Result\\" + "Cuting_1_" + str(x + 1) + ".tif"

		in_ds = gdal.Open(In_File)

		X_Size = in_ds.RasterXSize

		Y_Size = in_ds.RasterYSize

		temp_X = int((X_Size - 1024) / 2)

		temp_Y = int((Y_Size - 1024) / 2)

		os.system(
			"gdal_translate.exe" + " " + "-srcwin" + " " + str(temp_X) + " " + str(
				temp_Y) + " " + "1024" + " " + "1024" + " " + In_File + " " + Out_File)


def Sampling_1():
	for x in range(50):
		In_File = "D:\\Result\\" + "Woord_1_" + str(x + 1) + ".tif"

		Out_File = "D:\\Result\\" + "Sampling_1_" + str(x + 1) + ".tif"

		in_ds = gdal.Open(In_File)

		geotransform = list(in_ds.GetGeoTransform())

		temp = 0.000035 / geotransform[1]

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
	for x in range(50):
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


def Mosaic_1():
	File_Url_1 = ' '

	File_Url_2 = ' '

	File_Url_3 = ' '

	File_Url_4 = ' '

	File_Url_5 = ' '

	for x in range(10):
		in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '

		File_Url_1 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_1 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_1.tif")

	for x in range(10, 20, 1):
		in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '

		File_Url_2 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_2 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_2.tif")

	for x in range(20, 30, 1):
		in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '

		File_Url_3 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_3 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_3.tif")

	for x in range(30, 40, 1):
		in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '

		File_Url_4 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_4 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_4.tif")

	for x in range(40, 50, 1):
		in_File = "D:\\Result\\" + "Woord_2_" + str(x + 1) + ".tif" + ' '

		File_Url_5 += in_File

	os.system(
		"python" + " " + "gdal_merge.py" + " " + File_Url_5 + " " + "-o" + " " + "D:\\Result\\Result_mosaic_5.tif")


def Woord_3():
	for x in range(5):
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

	Result = "D:\\Result\\Push_Data.tif"

	for x in range(5):
		in_File = "D:\\Result\\Result_mosaic_Coord_" + str(x + 1) + ".tif" + ' '

		File_Url_All += in_File

	os.system("python" + " " + "gdal_merge.py" + " " + File_Url_All + " " + "-o" + " " + Result)


def Sum():
	File("D:\\Data\\east-red")

	Woord_1()
	#
	Sampling_1()

	Cuting_1()

	Woord_2()

	Mosaic_1()

	Woord_3()

	Mosaic_2()


if __name__ == '__main__':

	Sum()
