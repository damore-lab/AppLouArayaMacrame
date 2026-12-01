# syntax=docker/dockerfile:1
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /build
ARG SERVICIO
COPY ${SERVICIO}/gradle/ ./gradle/
COPY ${SERVICIO}/gradlew ${SERVICIO}/settings.gradle ${SERVICIO}/build.gradle ./
RUN sed -i 's/\r$//' gradlew
COPY ${SERVICIO}/src/ ./src/
RUN --mount=type=cache,target=/root/.gradle \
    sh ./gradlew --no-daemon --max-workers=2 bootJar && cp build/libs/*.jar /backend.jar

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update \
    && apt-get install --no-install-recommends -y curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 10001 backend \
    && useradd --system --uid 10001 --gid backend --no-create-home backend \
    && install -d -o backend -g backend /app/data
WORKDIR /app
COPY --from=build /backend.jar ./backend.jar
USER backend
ENTRYPOINT ["java", "-jar", "/app/backend.jar"]
