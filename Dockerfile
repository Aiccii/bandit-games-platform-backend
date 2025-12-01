FROM eclipse-temurin:21-jdk-alpine
LABEL authors="Team6"

WORKDIR /app

COPY . .

RUN ./mvnw clean package -DskipTests

COPY target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
