FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY target/kafka-api-0.1.jar kafka-api-0.1.jar

ENTRYPOINT ["java","-jar","/app/kafka-api-0.1.jar"]