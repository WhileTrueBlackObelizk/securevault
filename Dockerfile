# ── Stage 1: Build ─────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17-alpine AS build

WORKDIR /app

# Copy Maven config for dependency resolution
COPY pom.xml .

# Download dependencies (cached if pom.xml hasn't changed)
RUN mvn dependency:go-offline -B --quiet

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests -B --quiet && \
    ls -lah target/*.jar

# ── Stage 2: Runtime ──────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="SecureVault"
LABEL description="Encrypted Password & Notes Manager"

WORKDIR /app

# Create non-root user for security
RUN addgroup -S vault && adduser -S vault -G vault

# Create data directory with proper permissions
RUN mkdir -p /app/data && chown -R vault:vault /app

USER vault

# Copy JAR from build stage
COPY --from=build /app/target/securevault-*.jar app.jar

# Health check endpoint (optional - requires implementing /api/health)
HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=40s \
    CMD wget --quiet --tries=1 --spider http://localhost:8443/api/health || exit 1

EXPOSE 8443

# Run application with security options
ENTRYPOINT [ \
    "java", \
    "-XX:+UseG1GC", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:-OmitStackTraceInFastThrow", \
    "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-dev}", \
    "-jar", \
    "app.jar" \
]
