FROM maven:3.10.3-amazoncorretto-21@sha256:f4b8761050882c5a4b252503f8ad834d53b9f8f4954da0ff21ff60ca5507f4f6 AS build
WORKDIR /app

COPY . .
RUN mvn clean package -s ./codebuild-mvn-settings.xml -DskipTests

FROM amazoncorretto:21.0.13@sha256:8f4c6f07eb3e83f9969f04b686411b31b645c07c4bc15fa420b3e10996cad45b

WORKDIR /app
COPY --from=build /app/target/kayttooikeus.jar .


CMD [ "java", "-XX:InitialRAMPercentage=80.0", "-XX:MaxRAMPercentage=80.0", "-Dspring.config.additional-location=classpath:/config/${ENV}.yml", "--add-opens", "java.base/java.lang=ALL-UNNAMED", "--add-opens", "java.base/java.util=ALL-UNNAMED", "-jar", "kayttooikeus.jar" ]
