FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/contacts.jar .
USER 10001
ENV HOST=0.0.0.0
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "contacts.jar"]
