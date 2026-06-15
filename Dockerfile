# syntax=docker/dockerfile:1
# ===================================================================
# my-blog 容器化镜像（多阶段构建）
#  - 构建阶段：Maven + JDK8 打包可执行 jar（prod profile，跳过测试）
#  - 运行阶段：仅含 JRE8，非 root 运行，体积更小、更安全
# ===================================================================

# ---------- 构建阶段 ----------
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /build

# 1) 先只复制 pom，预下载依赖，充分利用 Docker 层缓存
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# 2) 再复制源码并以 prod profile 打包（测试在 CI 流水线中执行）
COPY src ./src
RUN mvn -B -P prod clean package -DskipTests

# ---------- 运行阶段 ----------
FROM eclipse-temurin:8-jre-jammy
WORKDIR /app

# 非 root 用户运行，降低安全风险
RUN groupadd -r blog && useradd -r -g blog blog

# 复制可执行 jar（Spring Boot 重打包后 target 下仅有一个 *.jar 可执行包）
COPY --from=build /build/target/*.jar app.jar

# 日志目录（prod 配置写入 logs/my-blog.log）
RUN mkdir -p /app/logs && chown -R blog:blog /app
USER blog

# 默认运行 prod 环境；JAVA_OPTS 启用容器内存感知
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Duser.timezone=UTC"

EXPOSE 28083

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
