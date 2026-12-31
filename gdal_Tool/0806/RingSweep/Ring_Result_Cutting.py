
import numpy as np
import os
from osgeo import gdal
import datetime
import math
import xlwt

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

		# Num_X = D_X / GSD_X
		# 像元个数= 地面宽度/像素分辨率      总地面距离   像素分辨率

		X_pixel.append(GSD_X)

		Y_pixel.append(GSD_Y)

		Dis.append(D_X)  # 总地面距离

	num_pixel.append(int(1092/3.5))

	for x in range(1, len(step)):
		number = int(Dis[x] - Dis[x - 1])

		num_pixel.append(int(number/3.5))


def Right_Cutting():

	X_num = 1

	begin = 0

	for x in range(len(step)):
		Num = str(X_num)

		In_File ="D:\\Result\\Ring_Data.tif"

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

		print("X 方向... 已完成 %d 个.." % (x + 1))




Resolution_Calculation()


Right_Cutting()


