# Stage 1: Build/Dev (Has Maven + JDK)
FROM maven:3.9.6-eclipse-temurin-21 AS dev
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Build the JAR file
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk-alpine AS production
WORKDIR /app
COPY --from=dev /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]