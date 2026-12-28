-- SQL Migration: Create `brands` table for Assignment 4 – Brand Management
-- Project: MIS and Invoicing System
--
-- SAFETY NOTES:
--   - Does NOT modify or delete `users`, `groups`, or `chains` tables or records.
--   - Does NOT duplicate company or group columns in `brands`.
--   - Run manually on LOCAL MySQL first, verify everything works, and only run on
--     the live Render database with explicit approval and a verified backup.

-- ============================================================================
-- STEP 1: Verify prerequisite tables (read-only)
-- ============================================================================
SHOW CREATE TABLE `groups`;
SHOW CREATE TABLE chains;

-- ============================================================================
-- STEP 2: Create the `brands` table
-- ============================================================================
CREATE TABLE IF NOT EXISTS brands (
    brand_id INT NOT NULL AUTO_INCREMENT,
    brand_name VARCHAR(50) NOT NULL,
    chain_id INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (brand_id),
    UNIQUE KEY uk_brands_chain_brand_name (chain_id, brand_name),
    CONSTRAINT fk_brands_chain_id
        FOREIGN KEY (chain_id) REFERENCES chains (chain_id)
);

-- ============================================================================
-- STEP 3: Verify schema and confirm existing tables are intact
-- ============================================================================
SHOW TABLES;
SHOW CREATE TABLE brands;
SELECT COUNT(*) AS users_count FROM users;
SELECT COUNT(*) AS groups_count FROM `groups`;
SELECT COUNT(*) AS chains_count FROM chains;
SELECT COUNT(*) AS brands_count FROM brands;
