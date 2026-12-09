
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY . .

RUN chmod +x gradlew
RUN ./gradlew --no-daemon test installDist


FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/build/install/google-serp-extractor/ /app/

EXPOSE 8081

ENTRYPOINT ["/app/bin/google-serp-extractor"]
