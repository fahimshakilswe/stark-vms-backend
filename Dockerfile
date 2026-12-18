# ==========================================
# Stage 1: Build Spring Boot JAR with Maven
# ==========================================
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Cache Maven dependencies before copying source files
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy source and build package
COPY src ./src
RUN mvn -B clean package -DskipTests

# ==========================================
# Stage 2: Lightweight Java 21 Runtime Image
# ==========================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Run as non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy generated Spring Boot executable JAR
COPY --from=builder /app/target/stark-vms-backend-1.0.0.jar app.jar

# Expose Spring Boot default application port
EXPOSE 8080

# Allow optional JVM tuning flags via JAVA_OPTS
ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
