-- =============================================
-- JSON Dataset Engine - Schema Initialization
-- =============================================

CREATE TABLE IF NOT EXISTS dataset_records (
    id          BIGSERIAL    PRIMARY KEY,
    dataset_name VARCHAR(255) NOT NULL,
    json_data   JSONB        NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_dataset_name ON dataset_records (dataset_name);
