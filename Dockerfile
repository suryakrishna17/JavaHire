# Multi-stage production build using Eclipse Temurin JDK/JRE 25
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B clean package -DskipTests \
    && JAR_FILE="$(find target -maxdepth 1 -name 'job-portal-*.jar' ! -name '*.original' | head -n 1)" \
    && cp "$JAR_FILE" target/app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app

# Create non-root runtime user and persistent resume storage directory
RUN addgroup --system javahire && adduser --system --ingroup javahire javahire \
    && mkdir -p /app/data/resumes && chown -R javahire:javahire /app

USER javahire

COPY --from=build --chown=javahire:javahire /app/target/app.jar ./app.jar

ENV PORT=8080 \
    UPLOAD_DIR=/app/data/resumes \
    JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=60.0"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD curl -fsS http://localhost:${PORT}/actuator/health/readiness || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
