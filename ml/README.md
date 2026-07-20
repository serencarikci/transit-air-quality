# Transit Air Quality ML Service

This FastAPI app trains models, saves them with MLflow, and serves predictions.

Research notes are in `files/` (Colab PDF exports). The running code is in `app/`.

## Setup

```bash
cd ml
python3 -m venv .venv && source .venv/bin/activate
pip install -e ".[dev]"
pytest
uvicorn app.main:app --host 0.0.0.0 --port 8090
```

## API

| Method | Path | What it does |
|--------|------|----------------|
| GET | `/health` | Health check |
| POST | `/api/v1/training-jobs` | Start training (finishes in the same request) |
| GET | `/api/v1/training-jobs/{id}` | Training job status |
| GET | `/api/v1/models` | List saved models |
| POST | `/api/v1/models/{id}/activate` | Make a model active |
| POST | `/api/v1/models/{id}/predict` | Get a prediction |

### Prediction types

| Type | Target | Default algorithm | Features |
|------|--------|-------------------|----------|
| `INDOOR_AIR_QUALITY` | `airQuality` score | RandomForest | `co2`, `gasResistance`, `humidity`, `pressure`, `temperature` |
| `NEXT_15_MINUTE_CO2` | CO₂ in 15 minutes | RandomForest | transit feature set |
| `NEXT_STOP_OCCUPANCY` | next-stop occupancy | RandomForest | transit feature set |
| `AIR_QUALITY_RISK` | risk score 0–100 | RandomForest | transit feature set |
| `SENSOR_ANOMALY` | NORMAL / ANOMALY | IsolationForest (`contamination=0.2`) | transit feature set |

`INDOOR_AIR_QUALITY` labels (from Colab AQI bands): **GOOD** (≥98) · **FAIR** (≥94) · **POOR** (≥91) · **UNHEALTHY** (≥60) · **HAZARDOUS** (<60).

### Example: train indoor air quality

```bash
curl -s -X POST http://localhost:8090/api/v1/training-jobs \
  -H 'Content-Type: application/json' \
  -d '{"predictionType":"INDOOR_AIR_QUALITY","algorithm":"RANDOM_FOREST","datasetSize":2000}'
```

Algorithms: `LINEAR_REGRESSION` · `DECISION_TREE` · `RANDOM_FOREST` · `HIST_GRADIENT_BOOSTING` · `ISOLATION_FOREST`.

## Code layout

```
app/
  api/routes.py          # HTTP routes
  features/builder.py    # transit features + synthetic data
  features/indoor.py     # indoor sensor schema (from Colab)
  ml/algorithms.py       # models, metrics, AQI labels
  analysis.py            # correlation + min-max normalize
  services/              # training, prediction, registry
  models/schemas.py      # API models
files/                   # Colab PDF exports (reference only)
```

## Colab results report (`files/`)

Numbers below come from the PDF exports. Data: indoor IoT (Sensor 1/2, about 38,332 rows, 10–16 Aug 2022) and outdoor PM (Sensor 3 / OpenWeather–Kentkart).

### 1) Air quality regression — `AirQualityPredictionModel`

**Inputs:** `co2`, `gas_resistance`, `humidity`, `pressure`, `temperature`  
**Target:** `air_quality`  
**Split:** `train_test_split(test_size=0.2, random_state=70)` → 30,665 / 7,667

| Model | RMSE train | RMSE test | R² train | R² test |
|-------|------------|-----------|----------|---------|
| LinearRegression | 4.026 | **4.116** | 0.538 | **0.528** |
| DecisionTreeRegressor | ~0 | **0.538** | 1.000 | **0.992** |
| RandomForestRegressor | 0.113 | **0.319** | 0.9996 | **0.997** |

**AQI class counts** (from `air_quality` bands): Good 12,462 · Fair 8,904 · Unhealthy 8,587 · Poor 8,379.

**Note:** Classification tests in the same notebook (Logistic / DT / RF classifier on continuous `air_quality`) had test accuracy near 0. We did **not** ship them. The service uses regression plus AQI band labels.

**Best model for production:** RandomForest (lowest test RMSE, highest test R²).

### 2) Anomaly detection — IsolationForest (`AD_Sensor*`)

Shared settings: `n_estimators=100`, `max_samples='auto'`, `contamination=0.2`.

Colab “accuracy” = `100 − (IQR upper outlier count / N)`. This is **not** IsolationForest label accuracy. It is only an IQR reference rate.

#### Sensor 1 (CO₂, humidity, temperature) — N=38,332

| Feature | IQR outliers | IF `-1` count | Colab “accuracy” |
|---------|--------------|---------------|------------------|
| CO₂ | 1,016 | 7,650 | 97.35% |
| humidity | 17 | 7,650 | 99.96% |
| temperature | 0 | — | 100% |

#### Sensor 2 (air_quality, gas_resistance, humidity, pressure, temperature) — N=38,332

| Feature | IQR outliers | IF `-1` | Colab “accuracy” |
|---------|--------------|---------|------------------|
| air_quality | 0 | 7,635 | 100% |
| gas_resistance | 94 | 7,635 | 99.75% |
| humidity | 18 | 7,635 | 99.95% |
| pressure | 875 | 7,635 | 97.72% |
| temperature | 0 | 7,635 | 100% |

#### Sensor 3 (pm2.5, pm10) — N=2,123

| Feature | IQR outliers | IF `-1` | Colab “accuracy” |
|---------|--------------|---------|------------------|
| pm2.5 | 43 | 424 | 97.97% |
| pm10 | 38 | 424 | 98.21% |

### 3) Correlation — OpenWeather vs Kentkart (`OpenWeather-Kentkart`)

N=188 hourly rows. Pearson (summary):

| Pair | r |
|------|---|
| `pm2_5_OW` ↔ `pm10_OW` | **0.95** |
| `pm2_5_KK` ↔ `pm10_KK` | **0.84** |
| `pm2_5_OW` ↔ `pm2_5_KK` | **0.41** |
| `pm10_OW` ↔ `pm10_KK` | **0.49** |

OW and KK show medium correlation for the same pollutant. One source cannot replace the other.

### 4) Outdoor sensors (`Sensor-3`)

Same-type PM readings are strongly linked (example: `39_pm2_5` ↔ `39_pm10` ≈ **0.998**; `70_pm2_5` ↔ `75_pm2_5` ≈ **0.95**).

### 5) EDA / correlation notebooks

`EDA_*`, `Air Pollution Correlation (in/out)`, and `Data Table Display` are for charts and merged time series. They do not define model metrics. Helpers in `app/analysis.py` come from these notebooks.

## Design notes

- Train and test rows are split **by time** (safer than the random split in Colab).
- Unknown `modelId` → 404. Missing features → 400. No fake predictions.
- `files/` is reference only. It is not used at runtime.
