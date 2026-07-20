# Backend

Two deployable units:

| Unit | Artifact | Runs on |
|------|----------|---------|
| `app` | `app/target/transit-air-quality.war` | WebLogic (prod) / Tomcat 9 (Compose) |
| `stream-processing-job` | `stream-processing-job/target/stream-processing-job.jar` | Flink cluster — **not** WebLogic |

Stack: **Java 8**, **Spring Boot 2.7.18**, **Kafka 3.6.2**, **Flink 1.15.4**, TimescaleDB.

```text
CSV/JSON → app (WAR) → Kafka raw → Flink JAR
                              ├→ Kafka (validated / aggregates / alerts / DQ)
                              └→ TimescaleDB (optional JDBC)
         ← analytics read API ←┘
```

## Layout

```text
backend/
├── pom.xml                 # parent (version 1.0)
├── app/                    # ingestion + analytics WAR
├── stream-processing-job/  # Flink shaded JAR
├── libraries/
│   ├── domain-model/
│   ├── event-contracts/    # EventEnvelope, topics, payloads
│   └── test-fixtures/
├── infrastructure/
│   ├── postgres/           # Compose SQL migrations V1–V4 (+ V5)
│   ├── kafka/              # create-topics.sh
│   ├── keycloak/           # realm transitairquality
│   ├── observability/      # Prometheus, OTel, Loki
│   └── grafana/
└── datasets/               # synthetic samples + JSON Schema
```

Maven modules: `domain-model` → `event-contracts` → `test-fixtures` → `app` → `stream-processing-job`.

## Requirements

- JDK 8 (bytecode 1.8), Maven 3.9+
- Docker Compose for local infra (from **repo root**)

```bash
cp .env.example .env   # repo root
```

| Variable | Default | Meaning |
|----------|---------|---------|
| `APP_PORT` | `8080` | HTTP port |
| `JDBC_URL` | `jdbc:postgresql://localhost:5432/transitairquality` | DB |
| `POSTGRES_USER` / `POSTGRES_PASSWORD` | `transitairquality` / … | DB login |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Brokers |
| `KEYCLOAK_URL` / `KEYCLOAK_REALM` | `http://localhost:8081` / `transitairquality` | JWT issuer |
| `ML_SERVICE_URL` | `http://localhost:8090` | ML service |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | CORS |
| `ANONYMIZATION_SALT` | local salt | Plate anonymization |

## Build

```bash
mvn -f backend/pom.xml clean package
mvn -f backend/pom.xml clean package -DskipTests
mvn -f backend/pom.xml -pl app -am package -DskipTests
mvn -f backend/pom.xml -pl stream-processing-job -am package -DskipTests

# repo root shortcuts
make build && make test
```

## Run locally

```bash
# infra (+ optional full stack)
docker compose up -d postgres-timescaledb kafka kafka-init
make up   # full Compose, including app on :8080 as ROOT.war

# app in IDE / Maven (open security)
mvn -f backend/pom.xml -pl app -am spring-boot:run \
  -Dspring-boot.run.profiles=local
```

- Profile `local` / `test`: permitAll (no JWT)
- Health: http://localhost:8080/actuator/health  
- OpenAPI: http://localhost:8080/swagger-ui.html  
- API base: http://localhost:8080/api/v1  

Flink:

```bash
mvn -f backend/pom.xml -pl stream-processing-job -am package -DskipTests
flink run -c dev.transitairquality.stream.StreamJobApplication \
  backend/stream-processing-job/target/stream-processing-job.jar
```

Config: classpath `application.properties`, env, or `--key=value` (Kafka, windows, risk weights, `jdbc.enabled`).

## HTTP API

WebLogic context-root: `transit-air-quality` → `/transit-air-quality/api/v1/...`.

### Ingestion (ready)

| Method | Path |
|--------|------|
| `POST` | `/imports/telemetry` |
| `POST` | `/imports/occupancy` |
| `GET` | `/imports`, `/imports/{importId}`, `/imports/{importId}/errors` |
| `POST` | `/ingestion/indoor-payload`, `/ingestion/outdoor-payload` |

```bash
curl -F file=@backend/datasets/samples/telemetry/synthetic_iot_telemetry_metrics.csv \
  http://localhost:8080/api/v1/imports/telemetry
# or: make import-sample
```

### Analytics

Domain models + `ml-service` / `risk-score` config exist. REST controllers are still thin; the dashboard uses mock fallback until they land.

## Kafka

KRaft (no ZooKeeper). Topics created by `infrastructure/kafka/create-topics.sh` (`kafka-init`). Dev: 6 partitions, RF=1, auto-create off.

| Topic | Role |
|-------|------|
| `transit.telemetry.raw.v1` | Raw measurement |
| `transit.telemetry.validated.v1` | Validated |
| `transit.telemetry.invalid.v1` | DLQ |
| `transit.telemetry.late.v1` | Late |
| `transit.passenger.raw.v1` / `.validated.v1` | Occupancy |
| `transit.air-quality.aggregate.v1` | AQ window + risk |
| `transit.occupancy.aggregate.v1` | Occupancy aggregate |
| `transit.data-quality.issue.v1` | DQ |
| `transit.alert.created.v1` | Alerts |
| `transit.import.status.v1` | Import status |
| `transit.prediction.*` | ML (prepared) |

**Partition keys:** telemetry/passenger → `vehicleId`; imports → `importId`; sensor health → `sensorId`.  
Schemas: `datasets/schemas/` (+ copies in `event-contracts`).

## Flink pipeline

1. **Telemetry:** validate → dedup → watermark / late → normalize → window aggregate → risk → sensor silence  
2. **Occupancy:** validate → threshold alert → 1-minute aggregate  
3. **Sinks:** Kafka + optional JDBC upsert into `sensor_measurements`

## Database & security

- DB name `transitairquality`. Compose SQL: `infrastructure/postgres/migrations` (V1…V5). App Flyway: `app/src/main/resources/db/migration`.
- Secured profiles: Keycloak JWT (`transitairquality-api`), roles → `ROLE_*`. Health + OpenAPI stay public.
- Anonymization: `Anonymizer` + `ANONYMIZATION_SALT`.

## Observability & Docker

- Actuator: `/actuator/health`, `/actuator/prometheus`
- Compose: Prometheus scrape → `app:8080`; Grafana / Loki / Jaeger / OTel under `infrastructure/`
- Images: `app/Dockerfile` (Tomcat 9 / JDK 8), `stream-processing-job/Dockerfile` (`flink:1.15.4-java8`)
- CI: `.github/workflows/ci-backend.yml`, `docker-build.yml`

## WebLogic

1. `mvn -f backend/pom.xml -pl app -am -DskipTests package`  
2. Deploy `transit-air-quality.war`  
3. `WEB-INF/weblogic.xml`: context-root `transit-air-quality`, prefer-application-packages for Jackson/SLF4J  
4. Wire DB / Kafka / Keycloak via env or JNDI  
5. Submit Flink JAR to a separate cluster  

## Tests & samples

```bash
mvn -f backend/pom.xml test
```

Coverage includes domain, event envelope, CSV/import idempotency, hexagonal ArchUnit (`ingestion`, `analytics`).

Synthetic samples only: `datasets/samples/{telemetry,occupancy,indoor,outdoor}/`.

## See also

- [Root README](../README.md)  
- [frontend/README.md](../frontend/README.md) — `apiBaseUrl` = `http://localhost:8080/api/v1`  
- [ml/README.md](../ml/README.md)  
