# ============================================================
# Multi-stage Dockerfile for my-blog
# Stage 1: Build with Maven + JDK 8
# Stage 2: Runtime with JRE 8
# ============================================================

# ---- Build Stage ----
FROM maven:3.8-openjdk-8-slim AS builder

WORKDIR /build

# Cache dependencies first (layer caching optimization)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source and build
COPY src ./src
RUN mvn clean package -P prod -DskipTests -B

# ---- Runtime Stage ----
FROM openjdk:8-jre-slim

LABEL maintainer="blog-admin"
LABEL description="My Blog Application"

# Create non-root user for security
RUN groupadd -r blog && useradd -r -g blog blog

WORKDIR /app

# Copy the built jar from builder stage
COPY --from=builder /build/target/my-blog.jar app.jar

# Create log directory
RUN mkdir -p /var/log/my-blog && chown -R blog:blog /var/log/my-blog /app

# Switch to non-root user
USER blog

# Expose application port
EXPOSE 28083

# JVM options for production
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/var/log/my-blog/"

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:28083/ || exit 1

# Start the application with prod profile
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -Djava.security.egd=file:/dev/./urandom -jar app.jar --spring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}"]
