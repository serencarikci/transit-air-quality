-- =============================================================================
-- V1__extensions_and_core_tables.sql
-- TransitSense Phase 1 schema: TimescaleDB extension + core relational tables.
-- All timestamps are stored as timestamptz (UTC).
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS timescaledb;

-- -----------------------------------------------------------------------------
-- Reference / master data
-- -----------------------------------------------------------------------------

CREATE TABLE vehicles (
    id              UUID PRIMARY KEY,
    vehicle_id      TEXT NOT NULL UNIQUE,
    anonymized_plate TEXT,
    fleet_code      TEXT,
    capacity        INTEGER,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE sensors (
    id              UUID PRIMARY KEY,
    sensor_id       TEXT NOT NULL UNIQUE,
    sensor_model    TEXT NOT NULL,
    manufacturer    TEXT,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE sensor_installations (
    id              UUID PRIMARY KEY,
    vehicle_id      TEXT NOT NULL REFERENCES vehicles (vehicle_id),
    sensor_id       TEXT NOT NULL REFERENCES sensors (sensor_id),
    mount_location  TEXT,
    installed_at    TIMESTAMPTZ NOT NULL,
    removed_at      TIMESTAMPTZ,
    CONSTRAINT sensor_installations_active_chk
        CHECK (removed_at IS NULL OR removed_at >= installed_at)
);

CREATE INDEX idx_sensor_installations_vehicle
    ON sensor_installations (vehicle_id, installed_at DESC);

CREATE INDEX idx_sensor_installations_sensor
    ON sensor_installations (sensor_id, installed_at DESC);

CREATE TABLE stops (
    id              UUID PRIMARY KEY,
    stop_id         TEXT NOT NULL UNIQUE,
    name            TEXT,
    latitude        NUMERIC(10, 7),
    longitude       NUMERIC(10, 7),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE trips (
    id              UUID PRIMARY KEY,
    trip_id         TEXT NOT NULL UNIQUE,
    vehicle_id      TEXT NOT NULL REFERENCES vehicles (vehicle_id),
    route_id        TEXT,
    started_at      TIMESTAMPTZ NOT NULL,
    ended_at        TIMESTAMPTZ
);

CREATE INDEX idx_trips_vehicle_time ON trips (vehicle_id, started_at DESC);

-- -----------------------------------------------------------------------------
-- Time-series fact tables (hypertable conversion in V2)
-- -----------------------------------------------------------------------------

CREATE TABLE sensor_measurements (
    id              UUID NOT NULL,
    event_id        TEXT NOT NULL,
    vehicle_id      TEXT NOT NULL,
    sensor_id       TEXT NOT NULL,
    sensor_model    TEXT NOT NULL,
    metric          TEXT NOT NULL,
    numeric_value   NUMERIC(18, 6) NOT NULL,
    unit            TEXT NOT NULL,
    event_time      TIMESTAMPTZ NOT NULL,
    ingested_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    latitude        NUMERIC(10, 7),
    longitude       NUMERIC(10, 7),
    quality_status  TEXT NOT NULL,
    source_file     TEXT,
    metadata        JSONB NOT NULL DEFAULT '{}'::jsonb,
    PRIMARY KEY (id, event_time),
    CONSTRAINT sensor_measurements_event_id_unique UNIQUE (event_id, event_time)
);

CREATE TABLE passenger_observations (
    id                      UUID NOT NULL,
    vehicle_id              TEXT NOT NULL,
    stop_id                 TEXT NOT NULL,
    trip_id                 TEXT,
    event_time              TIMESTAMPTZ NOT NULL,
    passenger_ride_count    INTEGER,
    boarding_count          INTEGER,
    alighting_count         INTEGER,
    vehicle_capacity        INTEGER,
    occupancy_count         INTEGER,
    occupancy_ratio         NUMERIC(8, 4),
    multiplier              NUMERIC(8, 4),
    source_file             TEXT,
    ingested_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (id, event_time)
);

-- -----------------------------------------------------------------------------
-- Import tracking & quality
-- -----------------------------------------------------------------------------

CREATE TABLE dataset_imports (
    id                  UUID PRIMARY KEY,
    import_type         TEXT NOT NULL,
    original_filename   TEXT NOT NULL,
    checksum_sha256     TEXT NOT NULL,
    status              TEXT NOT NULL,
    total_rows          BIGINT NOT NULL DEFAULT 0,
    processed_rows      BIGINT NOT NULL DEFAULT 0,
    valid_rows          BIGINT NOT NULL DEFAULT 0,
    invalid_rows        BIGINT NOT NULL DEFAULT 0,
    duplicate_rows      BIGINT NOT NULL DEFAULT 0,
    started_at          TIMESTAMPTZ,
    completed_at        TIMESTAMPTZ,
    correlation_id      TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT dataset_imports_checksum_unique UNIQUE (checksum_sha256, import_type)
);

CREATE TABLE dataset_import_errors (
    id              UUID PRIMARY KEY,
    import_id       UUID NOT NULL REFERENCES dataset_imports (id),
    row_number      BIGINT,
    field           TEXT,
    raw_value       TEXT,
    error_code      TEXT NOT NULL,
    message         TEXT NOT NULL,
    detected_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_dataset_import_errors_import
    ON dataset_import_errors (import_id, row_number);

CREATE TABLE data_quality_issues (
    id              UUID PRIMARY KEY,
    issue_code      TEXT NOT NULL,
    severity        TEXT NOT NULL,
    entity_type     TEXT NOT NULL,
    entity_id       TEXT,
    field           TEXT,
    observed_value  TEXT,
    expected_rule   TEXT NOT NULL,
    message         TEXT NOT NULL,
    event_time      TIMESTAMPTZ,
    detected_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    source_file     TEXT
);

CREATE INDEX idx_data_quality_issues_code_time
    ON data_quality_issues (issue_code, detected_at DESC);

CREATE INDEX idx_data_quality_issues_entity
    ON data_quality_issues (entity_type, entity_id, detected_at DESC);

-- -----------------------------------------------------------------------------
-- Alerts, predictions, model registry
-- -----------------------------------------------------------------------------

CREATE TABLE alerts (
    id                  UUID PRIMARY KEY,
    alert_type          TEXT NOT NULL,
    severity            TEXT NOT NULL,
    vehicle_id          TEXT,
    sensor_id           TEXT,
    title               TEXT NOT NULL,
    message             TEXT NOT NULL,
    raised_at           TIMESTAMPTZ NOT NULL,
    acknowledged_at     TIMESTAMPTZ,
    resolved_at         TIMESTAMPTZ,
    acknowledged_by     TEXT
);

CREATE INDEX idx_alerts_vehicle_time ON alerts (vehicle_id, raised_at DESC);
CREATE INDEX idx_alerts_severity_time ON alerts (severity, raised_at DESC);

CREATE TABLE predictions (
    id                  UUID PRIMARY KEY,
    prediction_type     TEXT NOT NULL,
    model_id            TEXT NOT NULL,
    vehicle_id          TEXT,
    predicted_value     NUMERIC(18, 6),
    predicted_label     TEXT,
    requested_at        TIMESTAMPTZ NOT NULL,
    completed_at        TIMESTAMPTZ,
    features            JSONB NOT NULL DEFAULT '{}'::jsonb
);

CREATE INDEX idx_predictions_vehicle_time ON predictions (vehicle_id, requested_at DESC);

CREATE TABLE model_versions (
    id                      UUID PRIMARY KEY,
    model_id                TEXT NOT NULL,
    model_name              TEXT NOT NULL,
    model_version           TEXT NOT NULL,
    prediction_type         TEXT NOT NULL,
    algorithm               TEXT NOT NULL,
    training_started_at     TIMESTAMPTZ,
    training_completed_at   TIMESTAMPTZ,
    dataset_version         TEXT,
    feature_list            JSONB NOT NULL DEFAULT '[]'::jsonb,
    metrics                 JSONB NOT NULL DEFAULT '{}'::jsonb,
    status                  TEXT NOT NULL,
    artifact_path           TEXT,
    git_commit              TEXT,
    CONSTRAINT model_versions_unique UNIQUE (model_id, model_version)
);

CREATE INDEX idx_model_versions_status ON model_versions (status, prediction_type);
