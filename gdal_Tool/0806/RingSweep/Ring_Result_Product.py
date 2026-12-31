
import numpy as np
import os
from osgeo import gdal
import datetime
import math
import xlwt

os.chdir("D:\\gdal_Tool")

srcwin = '-srcwin'

null = ' '

gdal_translate = 'gdal_translate'

In_File = "D:\\Result\\Result_Merge.tif"

Result_File = "D:\\Result\\Result.tif"


def Result_Product():
	os.system(
		gdal_translate + null + srcwin + null + "0" + null + "0" + null + "51200" + null + "5120" + null + In_File + null + Result_File)

	print("图像生产流程完成... 已完成...")



Result_Product()
