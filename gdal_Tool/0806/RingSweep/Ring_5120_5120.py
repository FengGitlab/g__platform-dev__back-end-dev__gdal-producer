import os

os.chdir("D:\\gdal_Tool")

srcwin = '-srcwin'

null = ' '

gdal_translate = 'gdal_translate'


def Image_cutting():
	begin = 0

	for x in range(10):
		Num = str(x + 1)

		begin_X = str(begin)

		begin_Y = '0'

		Size_X = '5120'

		Size_Y = '5120'

		In_File = "D:\\Result\\Result.tif"

		Out_File = "D:\\Result\\5120_5120\\Result_" + Num + ".tif"

		os.system(
			gdal_translate + null + srcwin + null + begin_X + null + begin_Y + null + Size_X + null + Size_Y + null + In_File + null + Out_File)

		begin += 5120

		print("图像切片... 已完成 %d 个.." % (x + 1))


Image_cutting()
