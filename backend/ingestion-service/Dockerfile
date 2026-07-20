FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY backend/pom.xml backend/pom.xml
COPY backend/libraries backend/libraries
COPY backend/ingestion-service backend/ingestion-service
WORKDIR /workspace/backend
RUN mvn -pl ingestion-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/backend/ingestion-service/target/ingestion-service-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]
