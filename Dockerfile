FROM openjdk:17-jdk-slim
WORKDIR /app
COPY ./build/libs/livechatservice-0.0.1-SNAPSHOT.jar /app/livechatservice.jar
EXPOSE 8002
CMD ["java", "-jar", "livechatservice.jar"]
