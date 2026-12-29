-- SQL Migration: Create `invoice_payments` and `invoices` tables for Assignment 7 – Invoice Management System
-- Project: MIS and Invoicing System
--
-- Relationships:
--   estimates -> invoice_payments (preserves partial/full payment history even if an invoice is deleted)
--   estimates -> invoices (estimated_id FK)
--   chains    -> invoices (chain_id FK)
--
-- SAFETY NOTES:
--   - Does NOT modify, recreate, or delete `users`, `groups`, `chains`, `brands`, `zones`, or `estimates`.
--   - Keeps the `invoices` table limited to the exact required columns (no payment_id, amount_paid,
--     gst_details, pdf_path, email_status, or extra timestamp columns).
--   - Amount Paid is always calculated dynamically as (amount_payable - balance).
--   - Run manually on LOCAL MySQL first, verify everything works, and only run on
--     the live production database with explicit approval and a verified backup.

-- ============================================================================
-- STEP 1: Verify prerequisite tables (read-only)
-- ============================================================================
SHOW CREATE TABLE chains;
SHOW CREATE TABLE estimates;

-- ============================================================================
-- STEP 2: Create the `invoice_payments` table for payment history
-- ============================================================================
CREATE TABLE IF NOT EXISTS invoice_payments (
    payment_id INT NOT NULL AUTO_INCREMENT,
    estimated_id INT NOT NULL,
    amount_paid DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    payment_date DATETIME(6) NOT NULL,
    PRIMARY KEY (payment_id),
    KEY idx_invoice_payments_estimated_id (estimated_id),
    KEY idx_invoice_payments_payment_date (payment_date),
    CONSTRAINT fk_invoice_payments_estimated_id
        FOREIGN KEY (estimated_id) REFERENCES estimates (estimated_id)
);

-- ============================================================================
-- STEP 3: Create the `invoices` table
-- ============================================================================
CREATE TABLE IF NOT EXISTS invoices (
    id INT NOT NULL AUTO_INCREMENT,
    invoice_no INT NOT NULL,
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
-- STEP 4: Verify schema and confirm existing tables are intact
-- ============================================================================
SHOW TABLES;
SHOW CREATE TABLE invoice_payments;
SHOW CREATE TABLE invoices;
SELECT COUNT(*) AS estimates_count FROM estimates;
SELECT COUNT(*) AS invoice_payments_count FROM invoice_payments;
SELECT COUNT(*) AS invoices_count FROM invoices;
