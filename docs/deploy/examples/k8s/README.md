# Kubernetes 配置样例

对应说明：[05. Kubernetes 部署](../../05.Kubernetes部署.md)

## 文件顺序与作用

| 顺序 | 文件 | 作用 | 是否必须 |
| --- | --- | --- | --- |
| 01 | [`01.namespace-命名空间.yaml`](01.namespace-命名空间.yaml) | 创建 `therp` namespace | 必须 |
| 02 | [`02.configmap-非敏感配置.yaml`](02.configmap-非敏感配置.yaml) | 注入 Nacos、PostgreSQL、Redis、AI 等非敏感环境变量 | 必须 |
| 03 | [`03.secret-密钥示例.yaml`](03.secret-密钥示例.yaml) | 保存账号、密码、加密密钥和 AI Key | 必须替换后使用 |
| 04 | [`04.storage-报表共享存储.yaml`](04.storage-报表共享存储.yaml) | ERP 异步导出文件使用的 RWX PVC | 必须（单副本可改 RWO） |
| 05 | [`05.postgres-cnpg-可选数据库.yaml`](05.postgres-cnpg-可选数据库.yaml) | 集群内自建高可用 PostgreSQL（需 Operator） | 可选 |
| 06 | [`06.backend-后端应用.yaml`](06.backend-后端应用.yaml) | System/Auth/ERP/Gateway 的 Deployment、Service 和 PDB | 必须 |
| 07 | [`07.web-前端应用.yaml`](07.web-前端应用.yaml) | Web Deployment、Service 和 PDB | 必须 |
| 08 | [`08.ingress-外部入口.yaml`](08.ingress-外部入口.yaml) | 域名、TLS 和 Web Service 外部入口 | 使用 Ingress 时必需 |

## 执行顺序

以下命令以仓库根目录为当前目录：

```powershell
kubectl apply -f docs/deploy/examples/k8s/01.namespace-命名空间.yaml
kubectl apply -f docs/deploy/examples/k8s/02.configmap-非敏感配置.yaml

# 先复制 03.secret-密钥示例.yaml，替换全部 CHANGE_ME 后再 apply
kubectl apply -f therp-secret.yaml

kubectl apply -f docs/deploy/examples/k8s/04.storage-报表共享存储.yaml

# 仅自建 PostgreSQL 且已安装 CloudNativePG Operator 时执行
kubectl apply -f docs/deploy/examples/k8s/05.postgres-cnpg-可选数据库.yaml

kubectl apply -f docs/deploy/examples/k8s/06.backend-后端应用.yaml
kubectl apply -f docs/deploy/examples/k8s/07.web-前端应用.yaml
kubectl apply -f docs/deploy/examples/k8s/08.ingress-外部入口.yaml
```

说明：

- `06.backend-后端应用.yaml` 内含 11 个 Kubernetes 文档（4 个 Deployment、4 个 Service、3 个 PDB），执行一次即可全部创建。
- `08.ingress-外部入口.yaml` 依赖 Ingress Controller 和 TLS Secret；替换域名后再应用。
- `05` 是可选自建数据库方案；使用云数据库/托管 PostgreSQL 时跳过，并把 `02` 中的 JDBC 地址指向托管写入口。
- 所有镜像地址、域名、Nacos/数据库/Redis 地址和 Secret 都需按环境替换，示例值不能直接上生产。
