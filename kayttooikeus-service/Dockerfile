FROM maven:3.10.2-amazoncorretto-21@sha256:bcfd896a785c45e68a2d5722270b085ea7b62999ddd0fb43e791fbba76de259f AS build
WORKDIR /app

COPY . .
RUN mvn clean package -s ./codebuild-mvn-settings.xml -DskipTests

FROM amazoncorretto:21.0.13@sha256:9eb1adc70aa8efe5c731b2ab4f0988c43e9ce3ff4de746518f169f1089aa7b63

WORKDIR /app
COPY --from=build /app/target/kayttooikeus.jar .


CMD [ "java", "-XX:InitialRAMPercentage=80.0", "-XX:MaxRAMPercentage=80.0", "-Dspring.config.additional-location=classpath:/config/${ENV}.yml", "--add-opens", "java.base/java.lang=ALL-UNNAMED", "--add-opens", "java.base/java.util=ALL-UNNAMED", "-jar", "kayttooikeus.jar" ]
