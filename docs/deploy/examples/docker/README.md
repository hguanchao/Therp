# Docker 配置样例

对应说明：[04. Docker 与 Compose 部署](../../04.Docker与Compose部署.md)

## 文件顺序

| 文件 | 用途 |
| --- | --- |
| [`01.backend.Dockerfile`](01.backend.Dockerfile) | 四个后端服务共用的 JRE 运行镜像 |
| [`02.web.Dockerfile`](02.web.Dockerfile) | 前端 pnpm 构建 + Nginx 运行镜像 |
| [`03.env.example`](03.env.example) | Compose 环境变量模板 |
| [`04.compose.yaml`](04.compose.yaml) | PostgreSQL、Redis、Nacos、四个后端和 Web 的单机编排 |

## 使用顺序

1. 在 `server` 目录执行 `mvn clean package`，准备后端可执行 JAR。
2. 参照 `03.env.example` 创建并填写 `.env`，替换全部 `CHANGE_ME` 和占位密钥。
3. 在 Nacos 导入 `docs/nacos` 下的配置。
4. 执行 `04.compose.yaml` 构建并启动全部服务。
5. Compose 前会按配置构建 `01`/`02` 镜像；也可参照主文档单独 `docker build` 后推送到仓库。

此 Compose 是单机开发/试点样例，不提供 PostgreSQL 主备、Redis Sentinel 或 Nacos 集群。
