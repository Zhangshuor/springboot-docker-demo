# 仅运行环境，JAR 由本机 mvn package 后通过挂载 target/*.jar 提供
FROM eclipse-temurin:17-jre-jammy
RUN groupadd -g 1000 app && useradd -u 1000 -g app -m -s /bin/bash app
WORKDIR /app
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
