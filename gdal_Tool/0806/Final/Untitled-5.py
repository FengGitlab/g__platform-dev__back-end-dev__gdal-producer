import math
import numpy as np
from osgeo import gdal
import os

R = 6371004

H = 500000

step = np.arange(0.1, 45.1, 0.1)

pi = math.pi

X_pixel = []

Y_pixel = []

Dis = []

num_pixel = []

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

        print(D_X)

    first = int(Dis[0])

    num_pixel.append(first)

    for x in range(1, 450):
        number = int(Dis[x] - Dis[x - 1])

        num_pixel.append(number)
        # print(number)

def Left_Cutting():
    begin = 0

    Y_num = 450

    for y in range(450):
        Num = str(Y_num)

        In_File = 'D:\\Result\\half_left.tif'

        Out_File = "D:\\Result\\Left_Cutting_" + Num + ".tif"

        in_ds = gdal.Open(In_File)

        begin_X = str(begin)

        begin_Y = '0'

        Size_X = str(num_pixel[449 - y])

        Size_Y = str(4096)

        print(begin_X + " " + begin_Y + " " + Size_X + " " + Size_Y + " " + In_File + " " + Out_File)
        # os.system(
        #     gdal_translate + " " + srcwin + " " + begin_X + " " + begin_Y + " " + Size_X + " " + Size_Y + " " + In_File + " " + Out_File)

        begin += num_pixel[449 - y]

        Y_num -= 1


# Resolution_Calculation()   
# Left_Cutting()

os.system("gdal_translate -srcwin 0 0 1985 4096 D:\Result\half_left.tif D:\Result\left_cut_449.tif")