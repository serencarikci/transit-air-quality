FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /workspace
COPY backend/pom.xml backend/pom.xml
COPY backend/libraries backend/libraries
COPY backend/app backend/app
COPY backend/stream-processing-job backend/stream-processing-job
WORKDIR /workspace/backend
RUN mvn -pl app -am -DskipTests package

FROM tomcat:9.0-jdk8-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /workspace/backend/app/target/transit-air-quality.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
