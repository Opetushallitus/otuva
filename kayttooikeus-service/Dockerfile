FROM maven:3.10.3-amazoncorretto-21@sha256:f4b8761050882c5a4b252503f8ad834d53b9f8f4954da0ff21ff60ca5507f4f6 AS build
WORKDIR /app

COPY . .
RUN mvn clean package -s ./codebuild-mvn-settings.xml -DskipTests

FROM amazoncorretto:21.0.13@sha256:fc1249635192ffe79bd3ed02a7c8c66898c7008c56aa787d1aaca007e7dd3172

WORKDIR /app
COPY --from=build /app/target/kayttooikeus.jar .


CMD [ "java", "-XX:InitialRAMPercentage=80.0", "-XX:MaxRAMPercentage=80.0", "-Dspring.config.additional-location=classpath:/config/${ENV}.yml", "--add-opens", "java.base/java.lang=ALL-UNNAMED", "--add-opens", "java.base/java.util=ALL-UNNAMED", "-jar", "kayttooikeus.jar" ]
