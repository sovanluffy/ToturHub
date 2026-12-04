# ==============================
# Stage 1: Build
# ==============================
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy pom.xml and download dependencies (layer caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build JAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# ==============================
# Stage 2: Runtime
# ==============================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user and uploads directory
RUN addgroup -S appgroup && adduser -S appuser -G appgroup \
    && mkdir -p /app/uploads \
    && chown -R appuser:appgroup /app

# Copy the built JAR from the build stage
COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

USER appuser

# Java 21 fast-startup + low-memory settings tuned for 512MB / 0.1 vCPU containers (Render Free Tier)
ENV JAVA_OPTS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xms64m -Xmx256m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=48m -Xss256k"

# Expose the default Spring Boot port
EXPOSE 8080

# Container healthcheck
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
    CMD wget -qO- http://localhost:8080/v3/api-docs > /dev/null || exit 1

# Run the Spring Boot app with exec so SIGTERM is forwarded to Java
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
