# Backend Dockerfile
FROM maven:3.9-openjdk-17 AS builder

WORKDIR /build
COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Runtime image
FROM openjdk:17-slim

WORKDIR /app
COPY --from=builder /build/target/student-skill-recommendation-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
