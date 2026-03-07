# 后端服务Dockerfile
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 复制sky-server模块的jar包
COPY sky-server/target/sky-server-1.0-SNAPSHOT.jar app.jar

# 创建上传文件目录
RUN mkdir -p /app/upload

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
