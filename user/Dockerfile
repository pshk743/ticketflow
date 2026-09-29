FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY ticket ./ticket/
COPY payment/pom.xml ./payment/
COPY payment/src ./payment/src/
COPY payment-processor ./payment-processor/
COPY user ./user/

RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/user/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

