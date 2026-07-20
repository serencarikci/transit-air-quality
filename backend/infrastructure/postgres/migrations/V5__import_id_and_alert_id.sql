-- =============================================================================
-- V5__import_id_and_alert_id.sql
-- Aligns import/alert identifiers with domain model (importId, alertId).
-- Safe to run after V1–V4. Uses IF NOT EXISTS patterns where possible.
-- =============================================================================

ALTER TABLE dataset_imports
    ADD COLUMN IF NOT EXISTS import_id TEXT;

UPDATE dataset_imports
SET import_id = id::text
WHERE import_id IS NULL;

ALTER TABLE dataset_imports
    ALTER COLUMN import_id SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_dataset_imports_import_id
    ON dataset_imports (import_id);

ALTER TABLE dataset_imports
    ADD COLUMN IF NOT EXISTS uploaded_by TEXT;

ALTER TABLE alerts
    ADD COLUMN IF NOT EXISTS alert_id TEXT;

UPDATE alerts
SET alert_id = id::text
WHERE alert_id IS NULL;

ALTER TABLE alerts
    ALTER COLUMN alert_id SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_alerts_alert_id
    ON alerts (alert_id);

ALTER TABLE alerts
    ADD COLUMN IF NOT EXISTS resolved_by TEXT;

ALTER TABLE predictions
    ADD COLUMN IF NOT EXISTS prediction_id TEXT;

UPDATE predictions
SET prediction_id = id::text
WHERE prediction_id IS NULL;

ALTER TABLE predictions
    ALTER COLUMN prediction_id SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_predictions_prediction_id
    ON predictions (prediction_id);
