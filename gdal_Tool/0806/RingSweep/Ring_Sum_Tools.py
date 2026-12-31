import numpy as np
import os
from osgeo import gdal
import datetime
import math
import xlwt
from numba import jit
from numba import  autojit

os.chdir("D:\\project\\Work\\2019_Working\\RingSweep")


def Result_Image_Preprocessing():

	os.system("python" + " " + "Ring_Result_Image_Preprocessing.py")

	print("图像预处理生产... 已完成...")


def Result_Cutting():
	os.system("python" + " " + "Ring_Result_Cutting.py")

	print("图像裁剪... 已完成...")


def Result_Sampling():
	os.system("python" + " " + "Ring_Result_Sampling.py")

	print("图像重采样... 已完成...")


def Result_Mosaic():

	os.system("python" + " " + "Ring_Result_Mosaic.py")

	print("图像拼接... 已完成...")

def Result_Product():

	os.system("python" + " " + "Smail_Result_Product.py")

	print("图像总流程生产... 已完成...")

def Gray8bit_10bit():

	os.system("python" + " " + "Gray8bit_10bit.py")

	print("图像8bit-10bit生产... 已完成...")

def Tile():

	os.system("python" + " " + "Smail_5120_5120.py")

	print("图像切片生产... 已完成...")

starttime = datetime.datetime.now()

# Result_Image_Preprocessing()   #图像预处理  主要是图像Left_Cutting and Right_Cutting   图像大小为702640*2

Result_Cutting()  #图像裁剪  按照公式将图像进行分块处理

# RGB_Trans_Gray()  # 图像RGB转灰度  主要是将三波段图像 转换为一波段图像

Result_Sampling()   #图像处理  对图像进行分辨率及尺度变换

Result_Mosaic()		#图像拼接 对多块图像进行拼接操作

# Result_Product()   #图像生产  生产出一幅 4*1000（Km）的图像

# Gray8bit_10bit()    #图像变换  将8Bit的图像变为10Bit

# Tile()		 #图像切片  将最终图像 切片为多个4096*4096的块

endtime = datetime.datetime.now()

print((endtime - starttime).seconds, end=' 秒')
