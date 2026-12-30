FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
RUN mvn -B -DskipTests -pl backend/payment-service -am package
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/backend/payment-service/target/payment-service-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
