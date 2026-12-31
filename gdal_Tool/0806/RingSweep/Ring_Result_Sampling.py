import numpy as np
import os
from osgeo import gdal
import datetime
import math

R = 6371004

H = 500000

pi = math.pi

X_pixel = []

Y_pixel = []

Dis = []

num_pixel = []

col_X = []

row_Y = []

step = np.arange(25.1, 45.1, 0.1)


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

		# 行和列的大小  rows = 行==YSize    col = 列==XSize

		gtiff_driver = gdal.GetDriverByName('GTiff')

		out_ds = gtiff_driver.Create(outFile, out_columns, out_rows, 1, 2)

		out_ds.SetProjection(in_ds.GetProjection())

		geotransform = list(in_ds.GetGeoTransform())

		# 分别是X 和Y方向
		geotransform[1] *= Num_X  # Pixel_X   方向的分辨率

		geotransform[5] *= Num_Y  # Pixel_Y    方向的分辨率

		out_ds.SetGeoTransform(geotransform)

		data = in_band.ReadAsArray(buf_xsize=out_columns, buf_ysize=out_rows)

		out_band = out_ds.GetRasterBand(1)

		out_band.WriteArray(data)

		out_band.FlushCache()

		out_band.ComputeStatistics(False)

		out_ds.BuildOverviews('average', [2, 4, 8, 16, 32, 64])

		print("X-方向-图像采样... 已完成 %d 个.." % (x + 1))

		del out_ds



Resolution_Calculation()


Right_Sampling()

