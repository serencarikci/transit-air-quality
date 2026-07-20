# ingestion-service

Hexagonal Spring Boot service for CSV/JSON ingestion, import tracking, and Kafka raw event publication.

## Run locally

```bash
# from repo root
mvn -f backend/pom.xml -pl ingestion-service -am spring-boot:run -Dspring-boot.run.profiles=local
```

Profile `local` permits all HTTP requests (no JWT). Use default profile with Keycloak for secured mode.

## Sample import

```bash
curl -F file=@backend/datasets/samples/telemetry/synthetic_iot_telemetry_metrics.csv \
  http://localhost:8082/api/v1/imports/telemetry
```

## Tests

```bash
mvn -f backend/pom.xml -pl ingestion-service -am test
```
