import xlrd


# 固定头部
RAW_DEFAULT_HEAD = b'\xeb\x90\xeb\x90\xeb\x90\xeb\x90'
# RAW文件其他固定头部参数
RAW_DEFAULT_PARAM = b'\x50\x10\x00\x00\x00\x00\x14\x00'

# 相机开始时间（324360006）
CAMERA_START_TIME = b'\x13\x55\x57\x46'
# 相机默认参数
CAMERA_DEFAULT_PARAM = b'\x55\x11\x00\x00'
# 相机毫秒微秒计数
CAMERA_MILLI_MICRO_SECOND = b'\x00\x05\x00\x00'  # 第二组数据需要加10毫秒
# 相机辅助数据，留5108个00
CAMERA_DATA = b'\x00' * 5108


def write_raw(raw_file_path, gnss_file_path, aocs_file_path):
    # raw_file = open(raw_file_path, "wb+")

    raw_content = RAW_DEFAULT_HEAD + RAW_DEFAULT_PARAM + CAMERA_START_TIME + \
        CAMERA_DEFAULT_PARAM + CAMERA_MILLI_MICRO_SECOND + CAMERA_DATA

    print(bytes(raw_content))

    gnss_workbook = xlrd.open_workbook(gnss_file_path)
    aocs_workbook = xlrd.open_workbook(aocs_file_path)
    gnss_sheet = gnss_workbook.sheet_by_index(0)
    aocs_sheet = aocs_workbook.sheet_by_index(0)

    # print(gnss_sheet)


if __name__ == "__main__":
    write_raw("D:\\res\\result.raw", "D:\\gdal_Tool\\GNSS.xls",
              "D:\\gdal_Tool\\AOCS.xls")
