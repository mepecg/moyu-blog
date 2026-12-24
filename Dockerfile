# syntax=docker/dockerfile:1

# 1. 构建 Vue 3 前端
FROM node:24-alpine AS frontend-build
WORKDIR /workspace/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# 2. 将前端构建产物与 Spring Boot 一起打包为可执行 JAR
FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /workspace/backend
COPY backend/pom.xml ./
RUN mvn -B -ntp -DskipTests dependency:go-offline
COPY backend/src ./src
COPY --from=frontend-build /workspace/frontend/dist /workspace/frontend/dist
RUN mvn -B -ntp -DskipTests package

# 3. 最小运行时镜像
FROM eclipse-temurin:21-jre-jammy AS runtime
ENV SPRING_PROFILES_ACTIVE=prod \
    SERVER_PORT=8080 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -Dfile.encoding=UTF-8"
WORKDIR /app
RUN groupadd --system moyu && useradd --system --gid moyu --uid 10001 --no-create-home moyu
COPY --from=backend-build --chown=moyu:moyu /workspace/backend/target/personal-blog-backend-1.0.0.jar /app/app.jar
USER moyu
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
