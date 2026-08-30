FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -ntp clean package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/mission-worker-*.jar app.jar

USER 10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
