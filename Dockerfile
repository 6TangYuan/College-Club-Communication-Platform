# ==================== 修仙社团 · Dockerfile ====================
# 多阶段构建：Maven 编译 → JRE 运行，最终镜像只含 JAR

# ---------- 阶段 1：Maven 构建 ----------
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
# 先复制 pom.xml，利用 Docker 缓存层加速（依赖不变时不重新下载）
COPY pom.xml .
RUN mvn dependency:go-offline -B
# 复制源码并打包（跳过测试，测试应在 CI 中跑）
COPY src ./src
RUN mvn package -DskipTests -B

# ---------- 阶段 2：运行镜像 ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
# 从构建阶段取 JAR
COPY --from=builder /build/target/cultivation-club-1.0-SNAPSHOT.jar app.jar
# 创建非 root 用户（安全最佳实践）
RUN addgroup --system app && adduser --system --ingroup app appuser
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
