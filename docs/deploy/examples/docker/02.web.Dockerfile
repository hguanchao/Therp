# 前端多阶段镜像：第一阶段构建静态资源，第二阶段只保留 Nginx 和 dist。
# 对应说明：../../04.Docker与Compose部署.md
# 必须以仓库根目录作为 docker build 上下文，才能读取 web 和 docs/deploy 下的文件。

# 阶段一：使用 Node 22 构建 Vue/Vite 页面。
FROM node:22-alpine AS build

WORKDIR /app
# 启用 Corepack 并固定 pnpm 版本，与仓库 pnpm-lock.yaml 保持一致。
RUN corepack enable && corepack prepare pnpm@12.29.0 --activate
# 先只复制依赖清单，利用 Docker 层缓存；依赖未变时不会重复安装。
COPY web/package.json web/pnpm-lock.yaml web/pnpm-workspace.yaml ./
RUN pnpm install --frozen-lockfile
# 只复制构建所需文件，避免把本机 node_modules、dist 和测试缓存带入构建层。
COPY web/index.html web/tsconfig.json web/vite.config.ts ./
COPY web/src ./src
COPY web/tests ./tests
RUN pnpm build

# 阶段二：只保留 Nginx 运行时、静态资源和反向代理配置。
FROM nginx:1.27-alpine

# 容器内配置监听 8080，不把 TLS 证书放进镜像；TLS 由宿主机 Nginx 或 Kubernetes Ingress 终止。
COPY docs/deploy/examples/nginx/02.Nginx容器配置.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
# 使用固定 UID 10001 的非 root 用户；Nginx 需要写缓存、日志和 PID 文件。
RUN chown -R 10001:10001 /usr/share/nginx/html /var/cache/nginx /var/log/nginx /etc/nginx/conf.d \
    && touch /var/run/nginx.pid \
    && chown 10001:10001 /var/run/nginx.pid

# 非 root 进程不能监听 1024 以下端口，因此 Nginx 配置使用 8080。
USER 10001:10001
EXPOSE 8080
