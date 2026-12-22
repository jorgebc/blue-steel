# Blue Steel API — production Docker image
# Target platform: linux/amd64 (PROD is a QNAP NAS and DEV is Render).
# Built by CI via: docker buildx build --platform linux/amd64 ...
#
# Single-stage packaging: CI builds and tests the JAR, then this image packages that JAR.
# The JAR is built by Maven in CI (mvn package -DskipTests) before Docker build.

FROM eclipse-temurin:25-jre-jammy@sha256:d36843a6f1af5d0aca01ef3d926e2220444eb19fe38e1b23cef3d663ef29b306

WORKDIR /app

# Copy the JAR produced by mvn package
COPY target/blue-steel-api-*.jar app.jar

# Container health probe
COPY docker/healthcheck.sh /usr/local/bin/healthcheck.sh
RUN chmod 0555 /usr/local/bin/healthcheck.sh

# Expose the default Spring Boot port
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=120s --retries=3 \
  CMD ["/usr/local/bin/healthcheck.sh"]

# Run as a non-root user
RUN groupadd --system --gid 1001 appgroup \
    && useradd --system --uid 1001 --gid appgroup appuser
USER appuser

# SerialGC: lowest-overhead collector for a single-core, low-memory container
# (the JVM already auto-selects it under <2 CPUs / <1792 MB — set explicitly for clarity).
# Percentage-based heap sizing keeps the image neutral across environments.
# An environment that sets JAVA_TOOL_OPTIONS replaces the WHOLE string, so it must include every required flag.
ENV JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -XX:InitialRAMPercentage=25 -XX:MaxRAMPercentage=50 -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=64m -XX:MaxDirectMemorySize=32m -Xss512k -XX:+ExitOnOutOfMemoryError"

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
