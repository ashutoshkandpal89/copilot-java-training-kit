# ============================================================
# Multi-stage Dockerfile for Spring Boot Maven Application
# ============================================================
# Stage 1: Build stage - Compile and package the application
# Stage 2: Runtime stage - Minimal image with JRE only
# ============================================================

# ─── STAGE 1: Build ─────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy pom.xml first for better Docker layer caching
COPY ClaimsService/pom.xml .

# Download dependencies (this layer is cached if pom.xml hasn't changed)
RUN mvn dependency:go-offline -B

# Copy source code
COPY ClaimsService/src ./src

# Build the application (skip tests for faster builds in CI/CD)
RUN mvn package -DskipTests -B

# ─── STAGE 2: Runtime ───────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Create non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy the JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar
COPY --from=builder /app/target/claims-service-1.0.0.jar app.jar

# Set ownership to non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose the application port
EXPOSE 8080

# Health check to verify the application is running
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
