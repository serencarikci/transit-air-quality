"""API contract tests covering training, model listing, activation, and prediction.

Verifies the "never invent fake predictions" rule: unknown models return 404
and incomplete feature payloads return 400.
"""

from __future__ import annotations

from typing import Any

from fastapi.testclient import TestClient

from app.features.builder import FEATURE_COLUMNS


def _train_model(client: TestClient, prediction_type: str, **overrides: Any) -> dict[str, Any]:
    payload = {"predictionType": prediction_type, "datasetSize": 300, "testSize": 0.2, **overrides}
    response = client.post("/api/v1/training-jobs", json=payload)
    assert response.status_code == 201, response.text
    body = response.json()
    assert body["status"] == "COMPLETED", body
    assert body["modelId"]
    return body


def test_health_endpoint_reports_up(client: TestClient) -> None:
    response = client.get("/health")
    assert response.status_code == 200
    body = response.json()
    assert body["status"] == "UP"
    assert body["service"]
    assert body["version"]


def test_predict_on_unknown_model_returns_404_never_fake_prediction(client: TestClient) -> None:
    response = client.post(
        "/api/v1/models/does-not-exist/predict",
        json={"features": dict.fromkeys(FEATURE_COLUMNS, 0.0)},
    )
    assert response.status_code == 404


def test_activate_unknown_model_returns_404(client: TestClient) -> None:
    response = client.post("/api/v1/models/does-not-exist/activate")
    assert response.status_code == 404


def test_get_unknown_training_job_returns_404(client: TestClient) -> None:
    response = client.get("/api/v1/training-jobs/does-not-exist")
    assert response.status_code == 404


def test_train_list_activate_and_predict_regression_model(client: TestClient) -> None:
    job = _train_model(client, "NEXT_15_MINUTE_CO2")
    model_id = job["modelId"]

    job_status = client.get(f"/api/v1/training-jobs/{job['id']}")
    assert job_status.status_code == 200
    assert job_status.json()["status"] == "COMPLETED"

    models_response = client.get("/api/v1/models", params={"predictionType": "NEXT_15_MINUTE_CO2"})
    assert models_response.status_code == 200
    listed_ids = [m["modelId"] for m in models_response.json()["models"]]
    assert model_id in listed_ids

    activate_response = client.post(f"/api/v1/models/{model_id}/activate")
    assert activate_response.status_code == 200
    assert activate_response.json()["status"] == "ACTIVE"

    predict_response = client.post(
        f"/api/v1/models/{model_id}/predict",
        json={"features": dict.fromkeys(FEATURE_COLUMNS, 500.0)},
    )
    assert predict_response.status_code == 200
    body = predict_response.json()
    assert body["modelId"] == model_id
    assert body["predictionType"] == "NEXT_15_MINUTE_CO2"
    assert isinstance(body["predictedValue"], float)
    assert body["predictedLabel"] is None


def test_predict_with_missing_feature_returns_400(client: TestClient) -> None:
    job = _train_model(client, "NEXT_15_MINUTE_CO2")
    model_id = job["modelId"]

    incomplete_features = dict.fromkeys(FEATURE_COLUMNS[:-1], 1.0)
    response = client.post(f"/api/v1/models/{model_id}/predict", json={"features": incomplete_features})
    assert response.status_code == 400


def test_sensor_anomaly_prediction_returns_anomaly_label(client: TestClient) -> None:
    """Predictions must work for freshly TRAINED models, not only ACTIVE ones."""
    job = _train_model(client, "SENSOR_ANOMALY")
    model_id = job["modelId"]

    response = client.post(
        f"/api/v1/models/{model_id}/predict",
        json={"features": dict.fromkeys(FEATURE_COLUMNS, 1.0)},
    )
    assert response.status_code == 200
    body = response.json()
    assert body["predictedLabel"] in {"ANOMALY", "NORMAL"}
    assert isinstance(body["predictedValue"], float)


def test_air_quality_risk_prediction_returns_risk_label(client: TestClient) -> None:
    job = _train_model(client, "AIR_QUALITY_RISK")
    model_id = job["modelId"]

    response = client.post(
        f"/api/v1/models/{model_id}/predict",
        json={"features": dict.fromkeys(FEATURE_COLUMNS, 5.0)},
    )
    assert response.status_code == 200
    body = response.json()
    assert body["predictedLabel"] in {"LOW", "MODERATE", "HIGH"}


def test_next_stop_occupancy_training_job_completes(client: TestClient) -> None:
    job = _train_model(client, "NEXT_STOP_OCCUPANCY")
    assert job["algorithm"] == "RANDOM_FOREST"
    assert job["metrics"]["mae"] >= 0.0


def test_indoor_air_quality_train_and_predict_with_aqi_label(client: TestClient) -> None:
    from app.features.indoor import INDOOR_FEATURE_COLUMNS

    job = _train_model(client, "INDOOR_AIR_QUALITY", algorithm="RANDOM_FOREST")
    assert job["algorithm"] == "RANDOM_FOREST"
    assert job["metrics"]["r2"] is not None

    model_id = job["modelId"]
    response = client.post(
        f"/api/v1/models/{model_id}/predict",
        json={
            "features": {
                "co2": 500.0,
                "gasResistance": 520000.0,
                "humidity": 35.0,
                "pressure": 909.0,
                "temperature": 32.0,
            }
        },
    )
    assert response.status_code == 200, response.text
    body = response.json()
    assert body["predictionType"] == "INDOOR_AIR_QUALITY"
    assert body["predictedLabel"] in {"GOOD", "FAIR", "POOR", "UNHEALTHY", "HAZARDOUS"}
    assert set(INDOOR_FEATURE_COLUMNS).issubset(body["features"])


def test_indoor_air_quality_decision_tree_trains(client: TestClient) -> None:
    job = _train_model(client, "INDOOR_AIR_QUALITY", algorithm="DECISION_TREE")
    assert job["status"] == "COMPLETED"
    assert job["algorithm"] == "DECISION_TREE"
