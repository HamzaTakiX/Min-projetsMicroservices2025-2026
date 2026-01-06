# ============================================
# Dockerfile - Eureka Server
# Multi-stage build with parent POM support
# ============================================

FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Copy parent POM first
COPY pom.xml ./pom.xml

# Copy this module
COPY eureka-server/pom.xml ./eureka-server/pom.xml
COPY eureka-server/src ./eureka-server/src

# Build only this module
WORKDIR /app/eureka-server
RUN mvn clean package -DskipTests -Dmaven.test.skip=true

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Add curl for healthchecks
RUN apk add --no-cache curl

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the built jar
COPY --from=builder /app/eureka-server/target/*.jar app.jar

# Expose port
EXPOSE 8761

# JVM optimizations for containers
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:+UseContainerSupport"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
