-- =============================================================================
-- V4__production_retention_compression.sql
-- OPTIONAL production policies. Left as no-op comments for development.
-- Enable via analytics-api production profile / Flyway placeholder in Phase 4+.
-- =============================================================================

-- Example (do NOT enable blindly in local dev):
-- ALTER TABLE sensor_measurements SET (
--   timescaledb.compress,
--   timescaledb.compress_segmentby = 'vehicle_id,sensor_id,metric'
-- );
-- SELECT add_compression_policy('sensor_measurements', INTERVAL '7 days');
-- SELECT add_retention_policy('sensor_measurements', INTERVAL '365 days');

SELECT 1;
