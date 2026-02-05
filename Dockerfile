FROM gradle:8.7-jdk17 AS build

WORKDIR /app
COPY . .
RUN gradle --no-daemon installDist

FROM eclipse-temurin:17-jre

WORKDIR /app
COPY --from=build /app/build/install/kotlin-server /app

EXPOSE 8080
CMD ["/app/bin/kotlin-server"]

