# Transit Air Quality

This project takes transit air-quality and occupancy data, processes it, stores it, and shows it on a dashboard.

## Dashboard preview

Sign in at http://localhost:4200 → **Continue as demo user**. Screenshots below use mock data when analytics-api is offline.

### Overview

`/overview`

![Overview](docs/screenshots/overview.png)

### Fleet

`/fleet` — searchable vehicle table + Leaflet map

![Fleet](docs/screenshots/fleet.png)

### Air Quality

`/air-quality`

![Air Quality](docs/screenshots/air-quality.png)

### Occupancy

`/occupancy`

![Occupancy](docs/screenshots/occupancy.png)

### Data Quality

`/data-quality`

![Data Quality](docs/screenshots/data-quality.png)

### Alerts

`/alerts`

![Alerts](docs/screenshots/alerts.png)

## What is in the repo

```
backend/   # Java services, database, Kafka, and sample data
ml/        # Python ML service (train and predict)
frontend/  # Angular dashboard
docs/      # Screenshots and docs assets
```

## Status

| Part | Status |
|------|--------|
| Domain + event contracts | OK |
| Timescale + Kafka (Compose) | OK |
| ingestion-service | OK |
| stream-processing-job (Flink) | OK |
| ml service | OK |
| analytics-api | In progress |
| frontend | Dashboard MVP ready (mock fallback) |
| Observability / Keycloak / CI | Configs ready |

## How data flows

```mermaid
flowchart LR
  Upload[CSV_JSON] --> Ingest[ingestion-service]
  Ingest --> KafkaRaw[Kafka_raw]
  KafkaRaw --> Flink[stream-processing-job]
  Flink --> KafkaAgg[Kafka_aggregates]
  Flink --> TS[(TimescaleDB)]
  KafkaAgg --> API[analytics-api]
  TS --> API
  API --> UI[frontend]
  API --> ML[ml]
```

## Tech stack

| Layer | Choice |
|-------|--------|
| Java / Spring | Java 21, Spring Boot 4.1.0 |
| Streaming | Kafka 4.3.1, Flink 2.2.1 |
| Database | PostgreSQL 16 + TimescaleDB |
| ML | Python 3.12, FastAPI, scikit-learn, MLflow |
| Frontend | Angular 19, Material, ECharts, Leaflet |
| Security | Keycloak realm `transitairquality` (demo JWT in local UI) |
| Observability | OTel, Prometheus, Grafana, Loki, Jaeger |

## Quick start

```bash
cp .env.example .env
make setup
make build
make test
make up
```

### Frontend only (dashboard demo)

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200 → **Sign in** → **Continue as demo user** → Overview.

### Demo users (Keycloak)

| User | Password | Roles |
|------|----------|-------|
| admin | admin | ADMIN, DATA_ENGINEER, ANALYST, VIEWER |
| engineer | engineer | DATA_ENGINEER, ANALYST, VIEWER |
| analyst | analyst | ANALYST, VIEWER |
| viewer | viewer | VIEWER |

### Sample import

```bash
curl -F file=@backend/datasets/samples/telemetry/synthetic_iot_telemetry_metrics.csv \
  http://localhost:8082/api/v1/imports/telemetry
```

### ML service

```bash
cd ml && pip install -e ".[dev]" && pytest
uvicorn app.main:app --port 8090
```

## Tests

```bash
make test
cd ml && pytest
```

## License

MIT — see [LICENSE](LICENSE).
