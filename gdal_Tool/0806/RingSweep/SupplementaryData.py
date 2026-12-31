import binascii
import numpy as np
import math
import xlrd
import struct


def WriteData():
    fileWrite = open("D:\\Result\\RingData.RAW", 'wb+')

    Track = xlrd.open_workbook("D:\\gdal_Tool\\GNSS.xls")

    Att = xlrd.open_workbook("D:\\gdal_Tool\\AOCS.xls")

    # 开始数据包  16

    num_1 = b'\xeb\x90\xeb\x90'

    num_2 = b'\xeb\x90\xeb\x90'

    num_3 = b'\x50\x10\x00\x00'

    num_4 = b'\x00\x00\x14\x00'

    PartOne = num_1 + num_2 + num_3 + num_4

    # 相机数据包  5120

    Came_1 = b'\x13\x55\x57\x46'

    Came_2 = b'\x55\x11\x00\x00'

    Came_3 = b'\x00\x05\x00\x00'  # 第二组数据需要加10毫秒

    Null = b'\x00'

    CameNull = Null * 5108

    PartTwo = Came_1 + Came_2 + Came_3 + CameNull

    TrackTable = Track.sheet_by_index(0)

    AttTable = Att.sheet_by_index(0)

    # TrackRows = TrackTable.nrows
    #
    # TrackCols = TrackTable.ncols

    # 轨道数据包  80

    fileWrite.write(bytes(PartOne + PartTwo))

    for col in range(1):
        # 获取单元格数据
        cell_value = TrackTable.cell(2, col).value

        Num = int(cell_value)

        fileWrite.write(bytes(struct.pack(">l", Num))[:])

    for col in range(7, 10, 1):
        # 获取单元格数据
        cell_value = TrackTable.cell(2, col).value

        Num = int(cell_value * 0.1)

        fileWrite.write(bytes(struct.pack(">l", Num))[:])

    for col in range(10, 13, 1):
        # 获取单元格数据
        cell_value = TrackTable.cell(2, col).value

        Num = int(cell_value * 0.01)

        fileWrite.write(bytes(struct.pack(">l", Num))[:])

    for col in range(1, 2, 1):
        # 获取单元格数据
        cell_value = TrackTable.cell(2, col).value

        Num = int(cell_value * 0.1)

        fileWrite.write(bytes(struct.pack(">l", Num))[:])

    for col in range(2, 3, 1):
        # 获取单元格数据
        cell_value = TrackTable.cell(2, col).value

        Num = int(cell_value * (3 * math.pow(10, -3) * math.pow(2, -27)))

        fileWrite.write(bytes(struct.pack(">l", Num))[:])

    for col in range(3, 7, 1):
        # 获取单元格数据
        cell_value = TrackTable.cell(2, col).value

        Num = int(cell_value * (math.pi * math.pow(2, -30)))

        fileWrite.write(bytes(struct.pack(">l", Num))[:])

    fileWrite.write(bytes(b'\x9C'))

    fileWrite.write(bytes(Null * 27))  # 80-(13*4+1)=27

    # 姿态数据包 386

    SysAttTemp = 360 / (math.pow(2, 30))

    fileWrite.write(
        bytes(struct.pack(">Q", int(AttTable.cell(2, 0).value)))[:])  # 88

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 2).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 1).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 4).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 3).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 6).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 5).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 8).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 7).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 10).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 9).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 12).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 11).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 14).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 13).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 16).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 15).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 18).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 17).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 20).value * SysAttTemp)))[:])

    fileWrite.write(
        bytes(struct.pack(">l", int(AttTable.cell(2, 19).value * SysAttTemp)))[:])

    # 226-88=138

    fileWrite.write(bytes(Null * 138))  # 138

    fileWrite.write(
        bytes(struct.pack(">Q", int(AttTable.cell(2, 0).value)))[:])  # 8

    fileWrite.write(bytes(Null * 104))  # 104

    for x in range(22, 26, 1):
        fileWrite.write(
            bytes(struct.pack(">h", int(AttTable.cell(2, x).value / 32767)))[:])  # 4

    for x in range(27, 31, 1):
        fileWrite.write(
            bytes(struct.pack(">h", int(AttTable.cell(2, x).value / 32767)))[:])  # 4

    for x in range(32, 36, 1):
        fileWrite.write(
            bytes(struct.pack(">h", int(AttTable.cell(2, x).value / 32767)))[:])  # 4

    for x in range(37, 41, 1):
        fileWrite.write(
            bytes(struct.pack(">h", int(AttTable.cell(2, x).value / 32767)))[:])  # 4

    for x in range(42, 46, 1):
        fileWrite.write(
            bytes(struct.pack(">h", int(AttTable.cell(2, x).value / 32767)))[:])  # 4

    for x in range(26, 46, 5):
        fileWrite.write(
            bytes(struct.pack(">h", int(AttTable.cell(2, x).value / 32767)))[:])  # 4

    fileWrite.write(bytes(Null * 4654))  # 5120-80-386=4654


def Test():
    SysAttTemp = 360 / (math.pow(2, 30))

    num = -57707657.81

    Res = num * SysAttTemp

    # print(str(struct.pack(">i", -15))[:])

    print(str(struct.pack(">I", 32))[:])


def ee():
    fileWrite = open("D:\\123.AUX", 'wb+')

    print(str(struct.pack(">l", -617360))[:])

    fileWrite.write(bytes(struct.pack(">h", int(-23157 / 32767)))[:])


WriteData()
