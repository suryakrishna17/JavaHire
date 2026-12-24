# Multi-stage production build using Eclipse Temurin JDK/JRE 25
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B clean package -DskipTests \
    && java -Djarmode=tools -jar target/job-portal-*.jar extract --layers --destination target/extracted

FROM eclipse-temurin:25-jre
WORKDIR /app

# Create non-root runtime user and persistent resume storage directory
RUN addgroup --system javahire && adduser --system --ingroup javahire javahire \
    && mkdir -p /app/data/resumes && chown -R javahire:javahire /app

USER javahire

COPY --from=build /app/target/extracted/dependencies/ ./
COPY --from=build /app/target/extracted/spring-boot-loader/ ./
COPY --from=build /app/target/extracted/snapshot-dependencies/ ./
COPY --from=build /app/target/extracted/application/ ./

ENV PORT=8080 \
    UPLOAD_DIR=/app/data/resumes \
    JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=60.0"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD curl -fsS http://localhost:${PORT}/actuator/health/readiness || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher"]
