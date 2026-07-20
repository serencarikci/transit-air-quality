-- =============================================================================
-- V3__continuous_aggregates.sql
-- Continuous aggregates for analytics API bucket queries.
-- Retention / compression policies are applied only in production (V4 optional).
-- =============================================================================

CREATE MATERIALIZED VIEW IF NOT EXISTS sensor_measurements_1m
WITH (timescaledb.continuous) AS
SELECT
    time_bucket(INTERVAL '1 minute', event_time) AS bucket,
    vehicle_id,
    sensor_id,
    metric,
    MIN(numeric_value) AS min_value,
    MAX(numeric_value) AS max_value,
    AVG(numeric_value) AS avg_value,
    STDDEV_SAMP(numeric_value) AS stddev_value,
    COUNT(*) AS sample_count
FROM sensor_measurements
WHERE quality_status IN ('VALID', 'SUSPECT')
GROUP BY bucket, vehicle_id, sensor_id, metric
WITH NO DATA;

CREATE MATERIALIZED VIEW IF NOT EXISTS sensor_measurements_5m
WITH (timescaledb.continuous) AS
SELECT
    time_bucket(INTERVAL '5 minutes', event_time) AS bucket,
    vehicle_id,
    sensor_id,
    metric,
    MIN(numeric_value) AS min_value,
    MAX(numeric_value) AS max_value,
    AVG(numeric_value) AS avg_value,
    STDDEV_SAMP(numeric_value) AS stddev_value,
    COUNT(*) AS sample_count
FROM sensor_measurements
WHERE quality_status IN ('VALID', 'SUSPECT')
GROUP BY bucket, vehicle_id, sensor_id, metric
WITH NO DATA;

CREATE MATERIALIZED VIEW IF NOT EXISTS sensor_measurements_1h
WITH (timescaledb.continuous) AS
SELECT
    time_bucket(INTERVAL '1 hour', event_time) AS bucket,
    vehicle_id,
    sensor_id,
    metric,
    MIN(numeric_value) AS min_value,
    MAX(numeric_value) AS max_value,
    AVG(numeric_value) AS avg_value,
    STDDEV_SAMP(numeric_value) AS stddev_value,
    COUNT(*) AS sample_count
FROM sensor_measurements
WHERE quality_status IN ('VALID', 'SUSPECT')
GROUP BY bucket, vehicle_id, sensor_id, metric
WITH NO DATA;

-- Vehicle-level air quality rollup (CO2 / PM focused)
CREATE MATERIALIZED VIEW IF NOT EXISTS vehicle_air_quality_5m
WITH (timescaledb.continuous) AS
SELECT
    time_bucket(INTERVAL '5 minutes', event_time) AS bucket,
    vehicle_id,
    metric,
    AVG(numeric_value) AS avg_value,
    MAX(numeric_value) AS max_value,
    COUNT(*) AS sample_count
FROM sensor_measurements
WHERE quality_status IN ('VALID', 'SUSPECT')
  AND metric IN ('CO2', 'PM25', 'PM10', 'VOC', 'TEMPERATURE', 'HUMIDITY')
GROUP BY bucket, vehicle_id, metric
WITH NO DATA;

CREATE MATERIALIZED VIEW IF NOT EXISTS vehicle_occupancy_5m
WITH (timescaledb.continuous) AS
SELECT
    time_bucket(INTERVAL '5 minutes', event_time) AS bucket,
    vehicle_id,
    AVG(occupancy_ratio) AS avg_occupancy_ratio,
    MAX(occupancy_count) AS max_occupancy_count,
    COUNT(*) AS observation_count
FROM passenger_observations
GROUP BY bucket, vehicle_id
WITH NO DATA;

-- Refresh policies (development-friendly intervals)
SELECT add_continuous_aggregate_policy(
    'sensor_measurements_1m',
    start_offset => INTERVAL '1 hour',
    end_offset => INTERVAL '1 minute',
    schedule_interval => INTERVAL '1 minute',
    if_not_exists => TRUE
);

SELECT add_continuous_aggregate_policy(
    'sensor_measurements_5m',
    start_offset => INTERVAL '6 hours',
    end_offset => INTERVAL '5 minutes',
    schedule_interval => INTERVAL '5 minutes',
    if_not_exists => TRUE
);

SELECT add_continuous_aggregate_policy(
    'sensor_measurements_1h',
    start_offset => INTERVAL '2 days',
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '15 minutes',
    if_not_exists => TRUE
);

SELECT add_continuous_aggregate_policy(
    'vehicle_air_quality_5m',
    start_offset => INTERVAL '6 hours',
    end_offset => INTERVAL '5 minutes',
    schedule_interval => INTERVAL '5 minutes',
    if_not_exists => TRUE
);

SELECT add_continuous_aggregate_policy(
    'vehicle_occupancy_5m',
    start_offset => INTERVAL '6 hours',
    end_offset => INTERVAL '5 minutes',
    schedule_interval => INTERVAL '5 minutes',
    if_not_exists => TRUE
);
