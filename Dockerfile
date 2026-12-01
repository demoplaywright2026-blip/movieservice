FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/MovieService.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java","-jar","app.jar"]


#Docker BuildKit is the modern build engine used by Docker to build container images more efficiently, faster,
# and with better caching capabilities.
# Enables BuildKit features such as cache mounts
# syntax=docker/dockerfile:1

# ---------- Build stage ----------
# Maven + JDK 21 image, used only for compiling; it is not part of the final image
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build

# Working directory for the build
WORKDIR /build

# Copy only pom.xml first, so dependencies are re-downloaded only when pom.xml changes
COPY pom.xml .

# Download dependencies; the cache mount keeps ~/.m2 between builds for speed
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B dependency:go-offline

# Copy the source code
COPY src ./src

# Build the jar; tests are skipped here (run them in your CI pipeline instead)
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B package -DskipTests

# ---------- Runtime stage ----------
# Small JRE-only image: no Maven, no compiler, smaller attack surface
FROM eclipse-temurin:21-jre-alpine

# Working directory for the app
WORKDIR /app

# Create a non-root user with a fixed numeric ID (needed for Kubernetes runAsNonRoot)
RUN addgroup -S -g 10001 app && adduser -S -u 10001 -G app app

# Copy the built jar from the build stage, owned by the non-root user
COPY --from=build --chown=10001:10001 /build/target/*.jar app.jar

# Run as the non-root user instead of root
USER 10001

# Documents the port the app listens on (does not publish it by itself)
EXPOSE 8082

# JVM settings:
#   MaxRAMPercentage=75     -> heap uses up to 75% of the container's memory limit
#   ExitOnOutOfMemoryError  -> JVM exits on OOM so Docker/Kubernetes can restart it
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

# Health check against Spring Boot's liveness endpoint:
#   interval=30s      -> check every 30 seconds
#   timeout=3s        -> fail the check if it takes longer than 3 seconds
#   start-period=60s  -> ignore failures for the first 60 seconds while the app starts
#   retries=3         -> mark unhealthy after 3 consecutive failures
# Requires management.endpoint.health.probes.enabled=true in application.properties
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8082/api/v1/health || exit 1

# Start the app; exec form makes Java PID 1 so it receives stop signals for graceful shutdown
ENTRYPOINT ["java", "-jar", "app.jar"]