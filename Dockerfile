# Stage 1: Build/Dev (Has Maven + JDK)
FROM maven:3.9.6-eclipse-temurin-21 AS dev
WORKDIR /app
COPY pom.xml .
COPY src ./src
# We don't run package here for dev; we let the compose file handle the run command

# Stage 2: Production (JRE only - smaller and faster for final deployment)
FROM eclipse-temurin:21-jdk-alpine AS production
WORKDIR /app
COPY --from=dev /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]