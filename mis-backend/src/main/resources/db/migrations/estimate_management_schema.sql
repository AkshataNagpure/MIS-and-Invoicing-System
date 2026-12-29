-- SQL Migration: Create `estimates` table for Assignment 6 – Estimate Management
-- Project: MIS and Invoicing System
--
-- Relationship: `groups` -> chains -> brands -> zones
--               chains -> estimates (chain_id FK for future Invoice Generation)
--
-- SAFETY NOTES:
--   - Does NOT modify, recreate, or delete `users`, `groups`, `chains`, `brands`, or `zones`.
--   - Uses `is_active` for soft activation and deactivation (no `is_deleted` column).
--   - Does NOT introduce a `normalized_name` column.
--   - Run manually on LOCAL MySQL first, verify everything works, and only run on
--     the live Render database with explicit approval and a verified backup.

-- ============================================================================
-- STEP 1: Verify prerequisite tables (read-only)
-- ============================================================================
SHOW CREATE TABLE `groups`;
SHOW CREATE TABLE chains;
SHOW CREATE TABLE brands;
SHOW CREATE TABLE zones;

-- ============================================================================
-- STEP 2: Create the `estimates` table
-- ============================================================================
CREATE TABLE IF NOT EXISTS estimates (
    estimated_id INT NOT NULL AUTO_INCREMENT,
    chain_id INT NOT NULL,
    group_name VARCHAR(50) NOT NULL,
    brand_name VARCHAR(50) NOT NULL,
    zone_name VARCHAR(50) NOT NULL,
    service VARCHAR(100) NOT NULL,
    qty INT NOT NULL,
    cost_per_unit DECIMAL(12,2) NOT NULL,
    total_cost DECIMAL(14,2) NOT NULL,
    delivery_date DATE NOT NULL,
    delivery_details VARCHAR(500) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (estimated_id),
    KEY idx_estimates_chain_id (chain_id),
    KEY idx_estimates_brand_name (brand_name),
    KEY idx_estimates_is_active (is_active),
    CONSTRAINT fk_estimates_chain_id
        FOREIGN KEY (chain_id) REFERENCES chains (chain_id)
);

-- ============================================================================
-- STEP 3: Verify schema and confirm existing tables are intact
-- ============================================================================
SHOW TABLES;
SHOW CREATE TABLE estimates;
SELECT COUNT(*) AS users_count FROM users;
SELECT COUNT(*) AS groups_count FROM `groups`;
SELECT COUNT(*) AS chains_count FROM chains;
SELECT COUNT(*) AS brands_count FROM brands;
SELECT COUNT(*) AS zones_count FROM zones;
SELECT COUNT(*) AS estimates_count FROM estimates;
