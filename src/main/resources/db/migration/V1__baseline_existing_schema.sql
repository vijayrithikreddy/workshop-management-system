-- ---------------------------------------------------------------------------
-- V1: Baseline schema of the existing Workshop Management application.
--
-- IMPORTANT:
--   * This migration is a baseline only. On an existing database Flyway
--     records it as already applied because baseline-on-migrate is enabled.
--   * It must never drop or recreate a table that may hold customer, vendor
--     or job data.
--   * IF NOT EXISTS keeps this file harmless if it is ever re-run manually.
-- ---------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS customers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    customer_type ENUM('INDIVIDUAL', 'BUSINESS') NOT NULL,
    name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100) DEFAULT NULL,
    mobile_number VARCHAR(10) NOT NULL,
    alternate_mobile_number VARCHAR(10) DEFAULT NULL,
    email VARCHAR(254) DEFAULT NULL,
    address VARCHAR(500) DEFAULT NULL,
    gst_number VARCHAR(15) DEFAULT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL,
    last_job_date DATE DEFAULT NULL,
    notes VARCHAR(1000) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS vendors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shop_name VARCHAR(150) NOT NULL,
    contact_name VARCHAR(100) DEFAULT NULL,
    contact_number VARCHAR(10) NOT NULL,
    alternate_number VARCHAR(10) DEFAULT NULL,
    address VARCHAR(500) DEFAULT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL,
    notes VARCHAR(1000) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS capabilities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    capability_name VARCHAR(100) NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_capability_name UNIQUE (capability_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    job_number VARCHAR(30) DEFAULT NULL,
    customer_id BIGINT DEFAULT NULL,
    job_date DATE DEFAULT NULL,
    expected_delivery_date DATE DEFAULT NULL,
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status ENUM('DRAFT', 'PENDING', 'IN_PROGRESS', 'PARTIALLY_COMPLETED', 'COMPLETED', 'CANCELLED') NOT NULL,
    notes VARCHAR(2000) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_jobs_job_number UNIQUE (job_number),
    KEY idx_jobs_customer_id (customer_id),
    CONSTRAINT fk_jobs_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    item_name VARCHAR(150) DEFAULT NULL,
    gear_type ENUM('SPUR', 'HELICAL', 'BEVEL', 'WORM', 'WORM_WHEEL', 'RACK', 'PINION', 'INTERNAL', 'SPECIAL') DEFAULT NULL,
    quantity INT DEFAULT NULL,
    unit_price DECIMAL(12, 2) DEFAULT NULL,
    material_type ENUM('EN353', 'EN19', 'EN8', 'EN24', 'EN36', 'HSS', 'SS', 'CAST_IRON', 'PB', 'EN31', 'OTHER') DEFAULT NULL,
    other_material_description VARCHAR(150) DEFAULT NULL,
    inspection_status ENUM('PENDING', 'PASSED', 'FAILED') NOT NULL DEFAULT 'PENDING',
    inspection_date DATE DEFAULT NULL,
    inspected_by VARCHAR(100) DEFAULT NULL,
    inspection_remarks VARCHAR(1000) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_items_job_id (job_id),
    CONSTRAINT fk_items_job FOREIGN KEY (job_id) REFERENCES jobs (id),
    CONSTRAINT chk_items_quantity CHECK (quantity IS NULL OR quantity >= 1)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS item_specifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    parameter_name VARCHAR(100) NOT NULL,
    parameter_value VARCHAR(255) NOT NULL,
    unit VARCHAR(30) DEFAULT NULL,
    category ENUM('COMMON', 'GEAR_SPECIFIC', 'CUSTOM') NOT NULL,
    display_order INT DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_item_specifications_item_id (item_id),
    CONSTRAINT fk_item_specifications_item FOREIGN KEY (item_id) REFERENCES items (id),
    CONSTRAINT chk_item_specifications_display_order CHECK (display_order IS NULL OR display_order >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS item_attachments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    storage_path VARCHAR(1000) NOT NULL,
    file_type ENUM('JPEG', 'PNG', 'WEBP') NOT NULL,
    attachment_type ENUM('HAND_DRAWN_SKETCH', 'SAMPLE_PHOTO', 'CUSTOMER_DRAWING', 'OTHER') NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    uploaded_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_item_attachments_stored_file_name UNIQUE (stored_file_name),
    KEY idx_item_attachments_item_id (item_id),
    CONSTRAINT fk_item_attachments_item FOREIGN KEY (item_id) REFERENCES items (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS vendor_capabilities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    vendor_id BIGINT NOT NULL,
    capability_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_vendor_capability UNIQUE (vendor_id, capability_id),
    KEY idx_vendor_capability_vendor (vendor_id),
    KEY idx_vendor_capability_capability (capability_id),
    CONSTRAINT fk_vendor_capabilities_vendor FOREIGN KEY (vendor_id) REFERENCES vendors (id),
    CONSTRAINT fk_vendor_capabilities_capability FOREIGN KEY (capability_id) REFERENCES capabilities (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- The existing Job number generator uses this table with INSERT IGNORE and
-- LAST_INSERT_ID(next_value + 1). It must exist for registration to work.
CREATE TABLE IF NOT EXISTS job_number_sequences (
    year INT NOT NULL,
    next_value INT NOT NULL DEFAULT 0,
    PRIMARY KEY (year)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
