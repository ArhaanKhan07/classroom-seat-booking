# ==============================================================================
# Multi-stage Dockerfile for Render Deployment
# Classroom Seat Booking System - Spring Boot 3.5 / Java 17
# ==============================================================================

# Stage 1: Build executable JAR using Maven & Eclipse Temurin JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml first to cache Maven dependencies across builds
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy application source and package JAR (tests run locally/CI)
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Lightweight JRE 17 runtime
FROM eclipse-temurin:17-jre
WORKDIR /app

# Create directory for H2 persistent database storage (mount a Render Disk at /app/data if desired)
RUN mkdir -p /app/data

# Copy built Spring Boot fat JAR from build stage
COPY --from=build /app/target/classroom-seat-booking-1.0.0.jar /app/app.jar

EXPOSE 8080

# Respect Render's dynamic PORT env var (defaults to 8080 locally) and cap heap for 512MB free tier
ENTRYPOINT ["sh", "-c", "java -Xmx384m -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
