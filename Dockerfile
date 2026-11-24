# ==========================================
# 1. Build Stage
# ==========================================
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy Maven POM and source files
COPY pom.xml ./pom.xml
COPY src ./src

# Build production JAR without running tests
RUN mvn clean package -DskipTests

# ==========================================
# 2. Production Runtime Stage
# ==========================================
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built jar from the build stage
COPY --from=build /app/target/*.jar app.jar

# Render dynamically injects $PORT (defaults to 8080 locally)
ENV PORT=8080
EXPOSE 8080

# Run with container-aware memory limits and dynamic port binding
ENTRYPOINT ["sh", "-c", "java -XX:MaxRAMPercentage=75.0 -Dserver.port=${PORT:-8080} -Djava.security.egd=file:/dev/./urandom -jar app.jar"]
