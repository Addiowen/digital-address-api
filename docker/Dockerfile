# ──────────────────────────────────────────────
# Runtime only — jar is built locally first:
#   cd digital-address-api
#   mvn clean package -DskipTests
# Then: docker-compose up -d --build
# ──────────────────────────────────────────────
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Security: non-root user
RUN groupadd --system appgroup && useradd --system --gid appgroup appuser
USER appuser

# Copy pre-built jar from project root target/
COPY --chown=appuser:appgroup target/digital-address-api.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:+UseG1GC", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}", \
    "-jar", "app.jar"]
