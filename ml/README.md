# ML service

FastAPI service: train models, store them under `model_registry/`, serve predictions. Optional MLflow tracking.

Default: http://localhost:8090  
Env prefix: `ML_SERVICE_*` (see `app/core/config.py`), e.g. `ML_SERVICE_PORT=8090`.

## Setup

```bash
cd ml
python3 -m venv .venv && source .venv/bin/activate
pip install -e ".[dev]"
pytest
uvicorn app.main:app --host 0.0.0.0 --port 8090
```

Docker: `ml/Dockerfile` (Compose can start the service on `ML_SERVICE_PORT`).

## API

| Method | Path |
|--------|------|
| `GET` | `/health` |
| `POST` | `/api/v1/training-jobs` |
| `GET` | `/api/v1/training-jobs/{id}` |
| `GET` | `/api/v1/models` |
| `POST` | `/api/v1/models/{id}/activate` |
| `POST` | `/api/v1/models/{id}/predict` |

### Prediction types

| Type | Target | Default model | Features |
|------|--------|---------------|----------|
| `INDOOR_AIR_QUALITY` | air-quality score | RandomForest | `co2`, `gasResistance`, `humidity`, `pressure`, `temperature` |
| `NEXT_15_MINUTE_CO2` | CO₂ in 15 min | RandomForest | transit feature set |
| `NEXT_STOP_OCCUPANCY` | next-stop occupancy | RandomForest | transit feature set |
| `AIR_QUALITY_RISK` | risk 0–100 | RandomForest | transit feature set |
| `SENSOR_ANOMALY` | NORMAL / ANOMALY | IsolationForest (`contamination=0.2`) | transit feature set |

AQI bands for `INDOOR_AIR_QUALITY`: GOOD ≥98 · FAIR ≥94 · POOR ≥91 · UNHEALTHY ≥60 · HAZARDOUS below 60.

Algorithms: `LINEAR_REGRESSION` · `DECISION_TREE` · `RANDOM_FOREST` · `HIST_GRADIENT_BOOSTING` · `ISOLATION_FOREST`.

```bash
curl -s -X POST http://localhost:8090/api/v1/training-jobs \
  -H 'Content-Type: application/json' \
  -d '{"predictionType":"INDOOR_AIR_QUALITY","algorithm":"RANDOM_FOREST","datasetSize":2000}'
```

## Layout

```text
app/
  api/routes.py
  features/          # transit + indoor synthetic features
  ml/algorithms.py   # estimators, metrics, AQI labels
  analysis.py        # correlation / normalize helpers
  services/          # training, prediction, registry
  models/schemas.py
tests/
```

## Behaviour

- Train/test split is **by time** (not random).
- Unknown `modelId` → 404; missing features → 400; no fabricated predictions.
- Registry directory is created on demand (`model_registry/` locally).

Backend calls this service via `ML_SERVICE_URL` (default `http://localhost:8090`).

## Research baseline (Colab)

Indoor IoT (~38k rows) + outdoor PM. Shipped default for indoor AQ is **RandomForest** (Colab test RMSE ≈ 0.32, R² ≈ 0.997 vs LinearRegression RMSE ≈ 4.1). Classifier notebooks were not ported. IsolationForest uses `contamination=0.2`; Colab “accuracy” figures were IQR-based reference rates, not IF label accuracy.
