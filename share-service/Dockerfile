# ============================================
# Dockerfile - Share Service
# Multi-stage build with parent POM support
# ============================================

FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Copy parent POM first
COPY pom.xml ./pom.xml

# Copy this module
COPY share-service/pom.xml ./share-service/pom.xml
COPY share-service/src ./share-service/src

# Build only this module
WORKDIR /app/share-service
RUN mvn clean package -DskipTests -Dmaven.test.skip=true

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app
RUN apk add --no-cache curl
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=builder /app/share-service/target/*.jar app.jar

EXPOSE 8085

ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:+UseContainerSupport"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
