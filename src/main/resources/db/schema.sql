-- ============================================================
-- Quantity Measurement Application – Database Schema
-- UC16: JDBC Database Integration
-- Compatible with H2, MySQL, and PostgreSQL
-- ============================================================

-- Main table: stores every measurement operation result
CREATE TABLE IF NOT EXISTS quantity_measurement_entity (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    result_value     DOUBLE        NOT NULL,
    operation        VARCHAR(50),
    measurement_type VARCHAR(50),
    is_error         BOOLEAN       NOT NULL DEFAULT FALSE,
    error_message    VARCHAR(500),
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Index for fast lookup by operation type (ADD, COMPARE, etc.)
CREATE INDEX IF NOT EXISTS idx_qme_operation
    ON quantity_measurement_entity (operation);

-- Index for fast lookup by measurement type (LENGTH, WEIGHT, etc.)
CREATE INDEX IF NOT EXISTS idx_qme_measurement_type
    ON quantity_measurement_entity (measurement_type);

-- Audit / history table: tracks every change to measurement records
CREATE TABLE IF NOT EXISTS quantity_measurement_history (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id        BIGINT        NOT NULL,
    action           VARCHAR(20)   NOT NULL,   -- INSERT, UPDATE, DELETE
    result_value     DOUBLE,
    operation        VARCHAR(50),
    measurement_type VARCHAR(50),
    changed_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_qmh_entity_id
    ON quantity_measurement_history (entity_id);
