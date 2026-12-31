# gdal_producer / gdal_Tool 归档说明

- 来源：`陈瀚\东方红\gdal-producer\src\main\java\com\orbita\gdal_producer`（用户给出的 H: 盘路径本机未挂载，实际内容位于 N: 盘同名目录）。
- 与 `g__platform-dev__back-end-dev__gdal-producer`（基线 `16b07b66a2f3`）全历史命中 1/45 = 2.22%，差异较大，基于基线建 `dev-own-1.0.0-gdal-tool` 分支。
- 与先前逐版本提交链不同：本分支已将同一目录的不同命名压缩/解压产物合并为单一目录，不在仓库中保留多余目录与压缩包。

## 0806 三份副本的合并结论

| 原始条目 | 实质 | 处理方式 |
|---|---|---|
| `gdal_Tool/0806/` | 19 个文件，完整目录（含 `Final/`、`PushSweep/`、`RingSweep/`、`.vscode/`） | 作为唯一目录保留 |
| `gdal_Tool/0806 (1)/` | 3 个文件，为 `0806.zip` 的部分解压副本 | 已合并，移除该目录 |
| `gdal_Tool/0806.zip` | 11 个 py，其中 10 个与 `0806/` 同路径 blob 完全一致 | 已合并，移除该压缩包 |

唯一差异位于 `RingSweep/SupplementaryData.py`：两版代码逻辑完全相同，仅缩进（空格 vs Tab）与 3 处路径字面量不同（`D:\Result\` / `D:\gdal_Tool\` 与 `D:\辅助数据\` / `D:\excel\`）。合并后主文件沿用 `0806/` 原版，另一变体以 `RingSweep/SupplementaryData.v2.py` 一并保留在同一目录内，无内容丢失。

## 真实双版本（保留）

- `gdal_Tool/util/GdalUtils.java`（323 行）与 `util/GdalUtils.java`（257 行）、`gdal_Tool/util/TifScanner.java`（128 行）与 `util/TifScanner.java`（158 行）为同名双版本，均按原始路径归档。
