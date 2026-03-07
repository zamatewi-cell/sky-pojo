# 项目文件清理报告（2026-03-03）

## 1. 清理目标
- 系统扫描项目目录，区分必要文件与可移除文件。
- 在不影响核心源码与依赖关系的前提下，清理无用/冗余/重复生成物。
- 删除前先备份并记录可追溯清单。

## 2. 文件保留标准
保留以下文件：
- 源码、配置、脚本、文档、依赖清单（`package.json`/`package-lock.json`/`pom.xml` 等）。
- 运行所需的第三方依赖目录（`node_modules`）本体。

可移除标准（本次执行）：
- 明确可再生的构建产物：`target/`、`dist/`。
- 明确可再生的本地缓存：`node_modules/.vite`、`node_modules/.tmp`。
- 运行日志：`*.log`。

未执行删除（风险控制）：
- `node_modules` 全量目录（会影响当前环境立即运行能力，故保留）。
- 功能源码及业务文档（即便存在内容相似，也未自动删改）。

## 3. 备份与追溯
- 备份目录：`.cleanup_backup/20260303_195215`
- 备份压缩包：`.cleanup_backup/20260303_195215/cleanup_backup.zip`
- 备份清单：`.cleanup_backup/20260303_195215/cleanup_manifest.csv`
- 删除记录：`.cleanup_backup/20260303_195215/removed_paths.txt`

## 4. 已移除文件/目录清单

| 路径 | 类型 | 文件数 | 大小（Bytes） | 清理原因 |
|---|---:|---:|---:|---|
| `backend/sky-common/target` | dir | 13 | 36,886 | Maven 构建产物，可重建 |
| `backend/sky-pojo/target` | dir | 42 | 361,020 | Maven 构建产物，可重建 |
| `backend/sky-server/target` | dir | 59 | 58,901,508 | Maven 构建产物，可重建 |
| `frontend/user-h5/dist` | dir | 25 | 1,613,410 | 前端打包产物，可重建 |
| `frontend/merchant/dist` | dir | 22 | 2,714,068 | 前端打包产物，可重建 |
| `frontend/admin/dist` | dir | 22 | 2,706,253 | 前端打包产物，可重建 |
| `frontend/user-h5/node_modules/.vite` | dir | 24 | 9,941,370 | Vite 本地缓存，可重建 |
| `frontend/merchant/node_modules/.vite` | dir | 24 | 19,934,179 | Vite 本地缓存，可重建 |
| `frontend/admin/node_modules/.vite` | dir | 24 | 19,934,179 | Vite 本地缓存，可重建 |
| `frontend/merchant/node_modules/.tmp` | dir | 2 | 1,069 | 临时目录，可重建 |
| `frontend/admin/node_modules/.tmp` | dir | 2 | 1,151 | 临时目录，可重建 |
| `backend/sky-server/run8080.out.log` | file | 1 | 176,500 | 运行日志，无业务价值 |
| `backend/sky-server/run8080.err.log` | file | 1 | 2 | 运行日志，无业务价值 |

## 5. 空间释放统计
- 删除总量（毛释放）：`116,321,595 Bytes`（约 `110.93 MB`）。
- 备份占用：`66,824,140 Bytes`（约 `63.73 MB`）。
- 净释放（当前工作区）：`49,497,455 Bytes`（约 `47.20 MB`）。

注：净释放 = 删除总量 - 备份占用。

## 6. 安全性校验
- 删除前已完成备份，且备份压缩包生成成功。
- 删除后逐项校验：13 个目标路径均不存在。
- 核心项目关键文件仍存在（`backend/pom.xml`、三端 `package.json`、`docker-compose.yml`、`README.md`）。

## 7. 后续建议
- 如确认无需回滚，可删除 `.cleanup_backup/` 以进一步释放约 63.73 MB。
- 继续保留 `node_modules`；若需要极限清理，可在确认后删除并通过 `npm install` 重新安装。
- 已新增 `.gitignore`，避免构建产物/缓存再次污染仓库。
