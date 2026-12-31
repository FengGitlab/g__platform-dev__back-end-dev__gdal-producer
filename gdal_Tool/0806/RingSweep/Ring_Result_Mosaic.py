
import numpy as np
import os
from osgeo import gdal
import datetime
import math
import xlwt

os.chdir("D:\\gdal_Tool")

null = ' '

gdal_merge = 'gdal_merge.py'

python = 'python'

Result = "D:\\Result\\Result.tif"


def Right_Mosaic():
	File_Url_1 = ' '

	File_Url_2 = ' '

	Out_File_1 = "D:\\Result\\Res_1.tif"

	Out_File_2 = "D:\\Result\\Res_2.tif"


	for x in range(1, 100, 1):
		in_File = "D:\\Result\\R_" + str(x) + ".tif" + ' '

		File_Url_1 += in_File

	os.system(python + null + gdal_merge + null + File_Url_1 + "-o" + null + Out_File_1)

	print("X方向-图像拼接... 已完成 100 个..")

	for x in range(100, 201, 1):
		in_File = "D:\\Result\\R_" + str(x) + ".tif" + ' '

		File_Url_2 += in_File

	os.system(python + null + gdal_merge + null + File_Url_2 + "-o" + null + Out_File_2)

	print("X方向-图像拼接... 已完成 200 个.." )


	os.system(
		python + null + gdal_merge + null + Out_File_1 + null + Out_File_2 + null  + "-o" + null + Result)

	print("X方向-图像拼接... 已完成全部..")


def Delte_All():
	os.remove("D:\\Result\\Res_1.tif")
	os.remove("D:\\Result\\Res_2.tif")

	for x in range(200):
		os.remove("D:\\Result\\R_" + str(x+1) + ".tif")
		os.remove("D:\\Result\\" + 'Right_' + str(x+1) + ".tif")


Right_Mosaic()

Delte_All()



