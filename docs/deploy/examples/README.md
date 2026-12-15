# 部署配置样例导读

本目录中的编号表示建议的阅读或执行顺序。所有配置都是示例模板，使用前必须替换镜像地址、域名、证书、Nacos/数据库/Redis 地址和 Secret。

## 目录说明

| 目录 | 说明 | 对应文档 |
| --- | --- | --- |
| [`nginx`](nginx/README.md) | 宿主机多网关负载均衡配置、容器/Kubernetes Nginx 配置 | [02. Nginx 配置](../02.Nginx反向代理与负载均衡.md) |
| [`docker`](docker/README.md) | 后端/前端 Dockerfile、环境变量、Compose 编排 | [04. Docker 与 Compose](../04.Docker与Compose部署.md) |
| [`k8s`](k8s/README.md) | Namespace、ConfigMap、Secret、PVC、后端/前端、Ingress 和可选 CloudNativePG | [05. Kubernetes 部署](../05.Kubernetes部署.md) |

## 使用原则

1. 先确认目标形态：单机 Compose 还是 Kubernetes，不要同时照搬两套入口配置。
2. 先准备中间件、Nacos 配置和数据库脚本，再启动应用。
3. `*.example*`、`CHANGE_ME`、`example.internal`、`registry.example.com` 都是占位值，不能直接用于生产。
4. 编号不表示必须全部使用：例如托管 PostgreSQL 时不需要应用 `05.postgres-cnpg-可选数据库.yaml`。
