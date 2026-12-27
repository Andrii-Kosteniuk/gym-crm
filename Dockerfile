FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

ARG MODULE

COPY . .

RUN mvn -B -pl "${MODULE}" -am clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

ARG MODULE

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=builder \
    /app/${MODULE}/target/${MODULE}-0.0.1-SNAPSHOT.jar \
    app.jar

USER 10001:10001

EXPOSE 8080 8081 8082 8761

ENTRYPOINT ["java", "-jar", "app.jar"]