FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy compiled jar from GitHub Actions or local Gradle build
COPY build/libs/*.jar app.jar

# Expose default Spring Boot port
EXPOSE 8080

# Run the executable jar
ENTRYPOINT ["java", "-jar", "app.jar"]
