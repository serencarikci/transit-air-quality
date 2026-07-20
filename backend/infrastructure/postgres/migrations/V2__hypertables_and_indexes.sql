-- =============================================================================
-- V2__hypertables_and_indexes.sql
-- Convert fact tables to hypertables and add query indexes.
-- =============================================================================

SELECT create_hypertable(
    'sensor_measurements',
    'event_time',
    chunk_time_interval => INTERVAL '1 day',
    if_not_exists => TRUE
);

SELECT create_hypertable(
    'passenger_observations',
    'event_time',
    chunk_time_interval => INTERVAL '7 days',
    if_not_exists => TRUE
);

-- sensor_measurements indexes (per platform query patterns)
CREATE INDEX IF NOT EXISTS idx_sensor_measurements_vehicle_time
    ON sensor_measurements (vehicle_id, event_time DESC);

CREATE INDEX IF NOT EXISTS idx_sensor_measurements_sensor_time
    ON sensor_measurements (sensor_id, event_time DESC);

CREATE INDEX IF NOT EXISTS idx_sensor_measurements_metric_time
    ON sensor_measurements (metric, event_time DESC);

CREATE INDEX IF NOT EXISTS idx_sensor_measurements_quality_time
    ON sensor_measurements (quality_status, event_time DESC);

CREATE INDEX IF NOT EXISTS idx_sensor_measurements_source_file
    ON sensor_measurements (source_file);

-- Unique event_id for effectively-once upserts (non-partitioned uniqueness via constraint already on (event_id, event_time)).
-- Additional lookup without event_time for idempotent consumers:
CREATE INDEX IF NOT EXISTS idx_sensor_measurements_event_id
    ON sensor_measurements (event_id);

-- passenger_observations indexes
CREATE INDEX IF NOT EXISTS idx_passenger_observations_vehicle_time
    ON passenger_observations (vehicle_id, event_time DESC);

CREATE INDEX IF NOT EXISTS idx_passenger_observations_stop_time
    ON passenger_observations (stop_id, event_time DESC);

CREATE INDEX IF NOT EXISTS idx_passenger_observations_trip_time
    ON passenger_observations (trip_id, event_time DESC);
