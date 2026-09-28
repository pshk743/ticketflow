FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY ticket ./ticket/
COPY payment ./payment/
COPY payment-processor ./payment-processor/
COPY user ./user/

RUN mvn clean package -DskipTests -pl payment-processor/payment-processor-service -am

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/payment-processor/payment-processor-service/target/*.jar app.jar

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
