FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy built jar
COPY target/*.jar app.jar

# Render provides PORT dynamically
ENV PORT=8080

# JVM tuning (optional but recommended)
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run Spring Boot on dynamic port
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=$PORT -jar app.jar"]