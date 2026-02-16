#stage 1: build
FROM maven:3.9-eclipse-temurin-17 AS build
LABEL authors="hamza"

WORKDIR /app
# compy pom.xml from parent because Dockerfile start reading from the parent of application, and run from his location
COPY pom.xml .
COPY common ./common
COPY iam ./iam
COPY core ./core

# -pl: Project List (build only iam module), -am: Also Make (Also build dependecies common module)
RUN mvn clean package -pl iam -am -DskipTests

# stage 2: run with java only
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/iam/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]