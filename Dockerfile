FROM eclipse-temurin:17-jdk-alpine
LABEL authors="RomanZhelnovachev"
WORKDIR /app
COPY target/bank-rest-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]