# Nginx 配置样例

对应说明：[02. Nginx 反向代理与负载均衡](../../02.Nginx反向代理与负载均衡.md)

## 文件选择

| 文件 | 使用场景 |
| --- | --- |
| [`01.Nginx虚拟机配置.conf`](01.Nginx虚拟机配置.conf) | Nginx 直接部署在虚拟机/物理机，代理多个网关主机地址 |
| [`02.Nginx容器配置.conf`](02.Nginx容器配置.conf) | Nginx 运行在 Docker/Kubernetes，upstream 使用服务名 `therp-gateway` |

两套文件二选一：

- 虚拟机部署使用 `01`，并替换域名、证书路径和 `upstream` 网关地址。
- Docker Compose 或 Kubernetes 使用 `02`，由镜像构建或 ConfigMap 挂载使用。

部署前执行 `nginx -t` 检查语法；容器内配置文件对应 `8080` 端口，外部 Service 或宿主机端口再做映射。
