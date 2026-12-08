-- ---------------------------------------------------------------------------
-- V2: Production flow, dynamic process master, specification templates,
--     payments, discount audit and optional Item unit.
--
-- All operations are additive. No existing table or data is dropped.
-- ---------------------------------------------------------------------------

-- Optional free-text unit for an Item. The workshop has not confirmed a unit
-- convention yet, therefore this column is nullable and is not constrained to
-- an enum. It is deliberately NOT used for automatic calculations.
ALTER TABLE items
    ADD COLUMN unit VARCHAR(30) DEFAULT NULL AFTER other_material_description;

CREATE INDEX idx_jobs_status ON jobs (status);
CREATE INDEX idx_jobs_expected_delivery_date ON jobs (expected_delivery_date);

-- ---------------------------------------------------------------------------
-- Dynamic process master (database-managed, not a Java enum)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS process_masters (
    id BIGINT NOT NULL AUTO_INCREMENT,
    process_name VARCHAR(100) NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    active BIT(1) NOT NULL DEFAULT b'1',
    display_order INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_process_masters_name UNIQUE (process_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- One row per planned process. The same row becomes the actual production-flow
-- record when addedToFlow is set. Historical vendor IDs are retained.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS item_processes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    process_master_id BIGINT NOT NULL,
    planned_sequence INT NOT NULL,
    added_to_flow BIT(1) NOT NULL DEFAULT b'0',
    actual_sequence INT DEFAULT NULL,
    execution_type VARCHAR(20) DEFAULT NULL,
    vendor_id BIGINT DEFAULT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    started_at DATETIME(6) DEFAULT NULL,
    completed_at DATETIME(6) DEFAULT NULL,
    notes VARCHAR(1000) DEFAULT NULL,
    active_flag TINYINT GENERATED ALWAYS AS (
        CASE WHEN status = 'IN_PROGRESS' THEN 1 ELSE NULL END
    ) STORED,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_item_processes_planned UNIQUE (item_id, process_master_id),
    CONSTRAINT uk_item_processes_actual_sequence UNIQUE (item_id, actual_sequence),
    CONSTRAINT uk_item_processes_one_active UNIQUE (item_id, active_flag),
    KEY idx_item_processes_item (item_id),
    KEY idx_item_processes_process_master (process_master_id),
    KEY idx_item_processes_vendor (vendor_id),
    KEY idx_item_processes_status (status),
    CONSTRAINT fk_item_processes_item FOREIGN KEY (item_id) REFERENCES items (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_processes_process_master FOREIGN KEY (process_master_id) REFERENCES process_masters (id),
    CONSTRAINT fk_item_processes_vendor FOREIGN KEY (vendor_id) REFERENCES vendors (id),
    CONSTRAINT chk_item_processes_planned_sequence CHECK (planned_sequence >= 1),
    CONSTRAINT chk_item_processes_actual_sequence CHECK (actual_sequence IS NULL OR actual_sequence >= 1),
    CONSTRAINT chk_item_processes_status CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT chk_item_processes_execution_type CHECK (execution_type IS NULL OR execution_type IN ('IN_HOUSE', 'OUTSIDE')),
    CONSTRAINT chk_item_processes_vendor_required CHECK (
        (execution_type IS NULL AND vendor_id IS NULL)
        OR (execution_type = 'IN_HOUSE' AND vendor_id IS NULL)
        OR (execution_type = 'OUTSIDE' AND vendor_id IS NOT NULL)
    )
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- Gear-specific specification templates. Actual ItemSpecification rows remain
-- independent of templates so historical values are never destroyed.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS specification_templates (
    id BIGINT NOT NULL AUTO_INCREMENT,
    gear_type VARCHAR(30) NOT NULL,
    template_name VARCHAR(150) NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_specification_templates_gear_type (gear_type),
    KEY idx_specification_templates_active (active)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS specification_template_fields (
    id BIGINT NOT NULL AUTO_INCREMENT,
    specification_template_id BIGINT NOT NULL,
    parameter_name VARCHAR(100) NOT NULL,
    display_label VARCHAR(150) NOT NULL,
    unit VARCHAR(30) DEFAULT NULL,
    input_type VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    required BIT(1) NOT NULL DEFAULT b'0',
    display_order INT NOT NULL DEFAULT 0,
    category VARCHAR(30) NOT NULL DEFAULT 'GEAR_SPECIFIC',
    active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_specification_template_fields_name UNIQUE (specification_template_id, parameter_name),
    KEY idx_specification_template_fields_template (specification_template_id),
    CONSTRAINT fk_specification_template_fields_template
        FOREIGN KEY (specification_template_id) REFERENCES specification_templates (id) ON DELETE CASCADE,
    CONSTRAINT chk_specification_template_fields_input_type CHECK (input_type IN ('TEXT', 'NUMBER', 'DECIMAL')),
    CONSTRAINT chk_specification_template_fields_category CHECK (category IN ('COMMON', 'GEAR_SPECIFIC', 'CUSTOM')),
    CONSTRAINT chk_specification_template_fields_display_order CHECK (display_order >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- Customer payments. Advance is simply the first CustomerPayment row.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    transaction_reference VARCHAR(100) DEFAULT NULL,
    notes VARCHAR(500) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_customer_payments_job (job_id),
    KEY idx_customer_payments_date (payment_date),
    CONSTRAINT fk_customer_payments_job FOREIGN KEY (job_id) REFERENCES jobs (id),
    CONSTRAINT chk_customer_payments_amount CHECK (amount > 0),
    CONSTRAINT chk_customer_payments_method CHECK (payment_method IN ('CASH', 'UPI', 'BANK_TRANSFER', 'CHEQUE', 'CARD', 'OTHER'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- Immutable audit trail for every authorised discount change.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS discount_audits (
    id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    previous_amount DECIMAL(12, 2) NOT NULL,
    new_amount DECIMAL(12, 2) NOT NULL,
    applied_by VARCHAR(100) NOT NULL,
    reason VARCHAR(500) DEFAULT NULL,
    applied_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_discount_audits_job (job_id),
    CONSTRAINT fk_discount_audits_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT chk_discount_audits_amounts CHECK (previous_amount >= 0 AND new_amount >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
