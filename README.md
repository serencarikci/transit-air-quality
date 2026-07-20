# Transit Air Quality

Platform for real-time air quality and occupancy on transit vehicles. It uses Kafka and Flink for streaming, TimescaleDB for storage, ML for predictions, and an Angular dashboard.

## Quick start

```bash
cp .env.example .env
make setup
make build
make up
```

| Service | URL |
|---------|-----|
| Dashboard | http://localhost:4200 |
| Backend app | http://localhost:8080 (`/api/v1`, Swagger `/swagger-ui.html`) |
| ML | http://localhost:8090 |
| Kafka UI | http://localhost:8088 |
| Keycloak | http://localhost:8081 |

**Dashboard only (mock data):** `cd frontend && npm install && npm start` → Sign in → **Continue as demo user**.

**Sample import** (app must be up):

```bash
make import-sample
# or:
curl -F file=@backend/datasets/samples/telemetry/synthetic_iot_telemetry_metrics.csv \
  http://localhost:8080/api/v1/imports/telemetry
```

**ML only:**

```bash
cd ml && python3 -m venv .venv && source .venv/bin/activate
pip install -e ".[dev]" && pytest
uvicorn app.main:app --host 0.0.0.0 --port 8090
```

### Demo users (Keycloak)

| User | Password | Roles |
|------|----------|-------|
| admin | admin | ADMIN, DATA_ENGINEER, ANALYST, VIEWER |
| engineer | engineer | DATA_ENGINEER, ANALYST, VIEWER |
| analyst | analyst | ANALYST, VIEWER |
| viewer | viewer | VIEWER |

Local UI login uses a **demo JWT** (no OIDC round-trip). Keycloak users apply when the API runs with a secured profile.

## Repo layout

```
backend/   Spring Boot WAR + Flink job + infra + sample data
frontend/  Angular 19 dashboard
ml/        FastAPI train / predict service
docs/      Screenshot assets
```

## Data flow

```mermaid
flowchart LR
  Upload[CSV_JSON] --> App[Spring_Boot_WAR]
  App --> KafkaRaw[Kafka_raw]
  KafkaRaw --> Flink[stream-processing-job]
  Flink --> KafkaAgg[Kafka_aggregates]
  Flink --> TS[(TimescaleDB)]
  KafkaAgg --> App
  TS --> App
  App --> UI[frontend]
  App --> ML[ml]
```

| Part | Status |
|------|--------|
| Ingestion API + Kafka publish | Ready |
| Flink stream job | Ready |
| Analytics REST | Domain ready; controllers still thin (UI uses mock fallback) |
| Frontend | MVP with mock fallback |
| ML service | Ready |
| Keycloak / observability / CI | Config present |

## Stack

| Layer | Choice |
|-------|--------|
| Backend | Java 8, Spring Boot 2.7.18, WAR (WebLogic / Tomcat) |
| Streaming | Kafka 3.6.2 (KRaft), Flink 1.15.4 |
| DB | PostgreSQL 16 + TimescaleDB |
| ML | Python 3.12, FastAPI, scikit-learn, MLflow |
| UI | Angular 19, Material, ECharts, Leaflet |
| Auth | Keycloak realm `transitairquality` |
| Ops | OTel, Prometheus, Grafana, Loki, Jaeger |

## Docs

| File | Scope |
|------|--------|
| [backend/README.md](backend/README.md) | Build, API, Kafka, Flink, WebLogic |
| [frontend/README.md](frontend/README.md) | Dashboard, auth, routes, env |
| [ml/README.md](ml/README.md) | Train / predict API |

Sample CSVs under `backend/datasets/` are **synthetic** — no real operational telemetry is published.

## Dashboard preview

Mock data when the backend is offline. Sign in at http://localhost:4200 → **Continue as demo user**.

`/overview` · `/fleet` · `/air-quality` · `/occupancy` · `/data-quality` · `/alerts`

![Overview](docs/screenshots/overview.png)
![Fleet](docs/screenshots/fleet.png)
![Air Quality](docs/screenshots/air-quality.png)
![Occupancy](docs/screenshots/occupancy.png)
![Data Quality](docs/screenshots/data-quality.png)
![Alerts](docs/screenshots/alerts.png)

## License

MIT — see [LICENSE](LICENSE).
