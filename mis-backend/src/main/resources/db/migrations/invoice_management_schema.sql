-- SQL Migration: Create / safely upgrade tables for Assignment 7 – Invoice Management System
-- Project: MIS and Invoicing System
--
-- Tables:
--   1. invoice_number_sequence  (concurrency-safe BIGINT sequential numbering starting at 1; never reused)
--   2. invoices                 (exact required columns; invoice_no BIGINT UNIQUE NOT NULL)
--   3. invoice_payments         (payment history with nullable invoice_id FK -> invoices(id) ON DELETE SET NULL)
--
-- SAFETY NOTES:
--   - Does NOT drop, truncate, or recreate populated tables.
--   - Does NOT modify `users`, `groups`, `chains`, `brands`, `zones`, or `estimates`.
--   - Preserves all existing invoice numbers, invoices, and payment history records.
--   - Initializes `invoice_number_sequence` from MAX(invoice_no) + 1 (or 1 if empty).
--   - Run manually on LOCAL MySQL first, verify everything works, and only run on
--     the live production database with explicit approval and a verified backup.

-- ============================================================================
-- STEP 1: Verify prerequisite tables (read-only)
-- ============================================================================
SHOW CREATE TABLE chains;
SHOW CREATE TABLE estimates;

-- ============================================================================
-- STEP 2: Create `invoices` table (fresh install)
-- ============================================================================
CREATE TABLE IF NOT EXISTS invoices (
    id INT NOT NULL AUTO_INCREMENT,
    invoice_no BIGINT NOT NULL,
    estimated_id INT NOT NULL,
    chain_id INT NOT NULL,
    service_details VARCHAR(50) NOT NULL,
    qty INT NOT NULL,
    cost_per_qty DECIMAL(12,2) NOT NULL,
    amount_payable DECIMAL(12,2) NOT NULL,
    balance DECIMAL(12,2) NOT NULL,
    date_of_payment DATETIME(6) NOT NULL,
    date_of_service DATE NOT NULL,
    delivery_details VARCHAR(100) NULL,
    email_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_invoices_invoice_no (invoice_no),
    UNIQUE KEY uk_invoices_estimate_payment_date (estimated_id, date_of_payment),
    KEY idx_invoices_estimated_id (estimated_id),
    KEY idx_invoices_chain_id (chain_id),
    CONSTRAINT fk_invoices_estimated_id
        FOREIGN KEY (estimated_id) REFERENCES estimates (estimated_id),
    CONSTRAINT fk_invoices_chain_id
        FOREIGN KEY (chain_id) REFERENCES chains (chain_id)
);

-- ============================================================================
-- STEP 3: Create `invoice_payments` table (fresh install)
-- ============================================================================
CREATE TABLE IF NOT EXISTS invoice_payments (
    payment_id INT NOT NULL AUTO_INCREMENT,
    estimated_id INT NOT NULL,
    invoice_id INT NULL,
    amount_paid DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    payment_date DATETIME(6) NOT NULL,
    PRIMARY KEY (payment_id),
    UNIQUE KEY uk_invoice_payments_invoice_id (invoice_id),
    KEY idx_invoice_payments_estimated_id (estimated_id),
    KEY idx_invoice_payments_payment_date (payment_date),
    CONSTRAINT fk_invoice_payments_estimated_id
        FOREIGN KEY (estimated_id) REFERENCES estimates (estimated_id),
    CONSTRAINT fk_invoice_payments_invoice_id
        FOREIGN KEY (invoice_id) REFERENCES invoices (id) ON DELETE SET NULL
);

-- ============================================================================
-- STEP 4: Safe in-place upgrades for existing installations (idempotent)
-- ============================================================================
-- 4a. Upgrade invoices.invoice_no from INT to BIGINT without losing existing rows
SET @inv_no_type := (
    SELECT DATA_TYPE
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'invoices'
      AND COLUMN_NAME = 'invoice_no'
);
SET @sql_modify_inv_no := IF(
    @inv_no_type IS NOT NULL AND LOWER(@inv_no_type) <> 'bigint',
    'ALTER TABLE invoices MODIFY COLUMN invoice_no BIGINT NOT NULL',
    'SELECT ''invoices.invoice_no already BIGINT'' AS info'
);
PREPARE stmt FROM @sql_modify_inv_no;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4b. Add invoice_payments.invoice_id (nullable) if missing
SET @has_invoice_id := (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'invoice_payments'
      AND COLUMN_NAME = 'invoice_id'
);
SET @sql_add_invoice_id := IF(
    @has_invoice_id = 0,
    'ALTER TABLE invoice_payments ADD COLUMN invoice_id INT NULL AFTER estimated_id',
    'SELECT ''invoice_payments.invoice_id already exists'' AS info'
);
PREPARE stmt FROM @sql_add_invoice_id;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4c. Backfill invoice_payments.invoice_id from existing invoices matching (estimated_id, date_of_payment)
UPDATE invoice_payments p
JOIN invoices i
  ON i.estimated_id = p.estimated_id
 AND i.date_of_payment = p.payment_date
SET p.invoice_id = i.id
WHERE p.invoice_id IS NULL;

-- 4d. Add unique constraint uk_invoice_payments_invoice_id if missing
SET @has_uk_pay_inv := (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'invoice_payments'
      AND INDEX_NAME = 'uk_invoice_payments_invoice_id'
);
SET @sql_add_uk_pay_inv := IF(
    @has_uk_pay_inv = 0,
    'ALTER TABLE invoice_payments ADD UNIQUE KEY uk_invoice_payments_invoice_id (invoice_id)',
    'SELECT ''uk_invoice_payments_invoice_id already exists'' AS info'
);
PREPARE stmt FROM @sql_add_uk_pay_inv;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4e. Add foreign key fk_invoice_payments_invoice_id (ON DELETE SET NULL) if missing
SET @has_fk_pay_inv := (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'invoice_payments'
      AND CONSTRAINT_NAME = 'fk_invoice_payments_invoice_id'
      AND CONSTRAINT_TYPE = 'FOREIGN KEY'
);
SET @sql_add_fk_pay_inv := IF(
    @has_fk_pay_inv = 0,
    'ALTER TABLE invoice_payments ADD CONSTRAINT fk_invoice_payments_invoice_id FOREIGN KEY (invoice_id) REFERENCES invoices (id) ON DELETE SET NULL',
    'SELECT ''fk_invoice_payments_invoice_id already exists'' AS info'
);
PREPARE stmt FROM @sql_add_fk_pay_inv;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ============================================================================
-- STEP 5: Create and initialize `invoice_number_sequence`
-- ============================================================================
CREATE TABLE IF NOT EXISTS invoice_number_sequence (
    sequence_name VARCHAR(50) NOT NULL,
    next_value BIGINT NOT NULL,
    PRIMARY KEY (sequence_name)
);

-- Initializes only if missing; never resets an existing sequence value!
INSERT IGNORE INTO invoice_number_sequence (sequence_name, next_value)
SELECT 'INVOICE_NO', COALESCE(MAX(invoice_no), 0) + 1
FROM invoices;

-- ============================================================================
-- STEP 6: Verify final schema and record counts
-- ============================================================================
SHOW CREATE TABLE invoices;
SHOW CREATE TABLE invoice_payments;
SHOW CREATE TABLE invoice_number_sequence;
SELECT * FROM invoice_number_sequence;
SELECT COUNT(*) AS estimates_count FROM estimates;
SELECT COUNT(*) AS invoice_payments_count FROM invoice_payments;
SELECT COUNT(*) AS invoices_count FROM invoices;
