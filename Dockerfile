# Stage 1: Build stage using Gradle
FROM gradle:8.7-jdk21-alpine AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src
RUN gradle bootJar --no-daemon

# Stage 2: Runtime stage using a lightweight JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /home/gradle/src/build/libs/*.jar app.jar

# Expose default Spring Boot port
EXPOSE 8080

# Run the executable jar
ENTRYPOINT ["java", "-jar", "app.jar"]
