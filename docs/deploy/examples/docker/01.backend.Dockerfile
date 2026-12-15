# 后端服务通用运行镜像。
# 对应说明：../../04.Docker与Compose部署.md
# 使用前先在 server 目录执行 mvn clean package，并以仓库根目录作为 docker build 上下文。

# 运行阶段只需要 JRE 21，不包含 Maven、源码和测试依赖。
FROM eclipse-temurin:21-jre

# 由 docker build --build-arg 传入待复制 JAR 相对路径，例如：
# server/therp-erp/therp-erp-biz/target/therp-erp-biz-1.0.0.jar
ARG JAR_FILE
# 仅用于镜像元数据 EXPOSE，实际监听端口由应用配置决定。
ARG APP_PORT=8080

# 创建固定 UID/GID 的非 root 用户，与 Kubernetes securityContext 中的 10001 对齐。
# 预先创建日志目录和报表目录，避免应用启动后因无写权限失败。
RUN groupadd --system --gid 10001 therp \
    && useradd --system --uid 10001 --gid therp --home-dir /app --shell /usr/sbin/nologin therp \
    && mkdir -p /app/logs /var/lib/therp/reports \
    && chown -R therp:therp /app /var/lib/therp

# 日志配置使用 ./logs，因此工作目录固定为 /app。
WORKDIR /app
# 将已构建好的单个 JAR 复制为固定文件名，运行阶段无需知道模块 target 路径。
COPY --chown=therp:therp ${JAR_FILE} /app/app.jar

# 容器进程以非 root 用户运行。
USER therp
EXPOSE ${APP_PORT}

# MaxRAMPercentage 让 JVM 按容器内存 limit 的 75% 设置堆上限；exec 形式可正确接收 SIGTERM。
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
