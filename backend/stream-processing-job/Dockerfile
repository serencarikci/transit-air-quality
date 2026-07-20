FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /workspace
COPY backend/pom.xml backend/pom.xml
COPY backend/libraries backend/libraries
COPY backend/app backend/app
COPY backend/stream-processing-job backend/stream-processing-job
WORKDIR /workspace/backend
RUN mvn -pl stream-processing-job -am -DskipTests package

FROM flink:1.15.4-java8
WORKDIR /opt/flink/usrlib
COPY --from=build /workspace/backend/stream-processing-job/target/stream-processing-job.jar /opt/flink/usrlib/job.jar
