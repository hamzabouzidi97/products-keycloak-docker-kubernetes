FROM maven:3.9-eclipse-temurin-17 AS build
LABEL authors="hamza"
WORKDIR /app

COPY pom.xml .
COPY common ./common
COPY core ./core
COPY iam ./iam

RUN mvn clean package -pl core -am -DskipTests

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built jar from build stage
COPY --from=build /app/core/target/*.jar app.jar

# Expose port
EXPOSE 8082

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
