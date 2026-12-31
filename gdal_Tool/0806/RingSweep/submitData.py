


# 参数分别是 辅助数据RAW文件，图像数据RAW文件，结果RAW文件
def WriteData():

	fw = open("D:\\Res_Push.RAW", 'ab+')

	read_1 = open("D:\\辅助数据\\RingData.RAW", 'rb')

	read_2 = open("D:\\Push_Data.RAW", 'rb')

	while True:
		a = read_1.read(1)

		if a != b'':
			fw.write(a)
		else:
			break

	while True:
		b = read_2.read(1)

		if b != b'':
			fw.write(b)
		else:
			break


WriteData()