-- SQL Migration: Create `zones` table for Assignment 5 – Zone Management (Subzone Management)
-- Project: MIS and Invoicing System
--
-- Relationship: `groups` -> chains -> brands -> zones
--
-- SAFETY NOTES:
--   - Does NOT modify, recreate, or delete `users`, `groups`, `chains`, or `brands`.
--   - Does NOT duplicate Group, Chain, or Brand names/IDs in `zones`.
--   - Does NOT introduce a `normalized_name` column.
--   - Run manually on LOCAL MySQL first, verify everything works, and only run on
--     the live Render database with explicit approval and a verified backup.

-- ============================================================================
-- STEP 1: Verify prerequisite tables (read-only)
-- ============================================================================
SHOW CREATE TABLE `groups`;
SHOW CREATE TABLE chains;
SHOW CREATE TABLE brands;

-- ============================================================================
-- STEP 2: Create the `zones` table
-- ============================================================================
CREATE TABLE IF NOT EXISTS zones (
    zone_id INT NOT NULL AUTO_INCREMENT,
    zone_name VARCHAR(50) NOT NULL,
    brand_id INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (zone_id),
    UNIQUE KEY uk_zones_brand_zone_name (brand_id, zone_name),
    KEY idx_zones_brand_id (brand_id),
    KEY idx_zones_is_active (is_active),
    CONSTRAINT fk_zones_brand_id
        FOREIGN KEY (brand_id) REFERENCES brands (brand_id)
);

-- ============================================================================
-- STEP 3: Verify schema and confirm existing tables are intact
-- ============================================================================
SHOW TABLES;
SHOW CREATE TABLE zones;
SELECT COUNT(*) AS users_count FROM users;
SELECT COUNT(*) AS groups_count FROM `groups`;
SELECT COUNT(*) AS chains_count FROM chains;
SELECT COUNT(*) AS brands_count FROM brands;
SELECT COUNT(*) AS zones_count FROM zones;
