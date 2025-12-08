FROM eclipse-temurin:21-jdk-alpine
LABEL authors="Team6"

WORKDIR /app

COPY . .

RUN ./mvnw clean package -DskipTests

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "target/bandit-backend-0.0.1-SNAPSHOT.jar"]
