ALTER TABLE dataset_imports ADD COLUMN IF NOT EXISTS import_id TEXT;
UPDATE dataset_imports SET import_id = id::text WHERE import_id IS NULL;
ALTER TABLE dataset_imports ALTER COLUMN import_id SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS uq_dataset_imports_import_id ON dataset_imports (import_id);
ALTER TABLE dataset_imports ADD COLUMN IF NOT EXISTS uploaded_by TEXT;
ALTER TABLE dataset_import_errors ADD COLUMN IF NOT EXISTS import_business_id TEXT;
