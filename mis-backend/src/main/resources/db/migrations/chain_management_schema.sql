-- SQL Migration: Rename/replace legacy `customer_chains` table with fresh `chains` table
-- Project: MIS and Invoicing System
--
-- SAFETY NOTES:
--   - Does NOT touch `users` or `customer_groups` tables or their records.
--   - Deletes ONLY the legacy `customer_chains` table (and its rows) if present.
--   - Run manually on LOCAL MySQL first, verify everything works, and only run on
--     the live Render database with explicit approval and a verified backup.

-- ============================================================================
-- STEP 1: Check for foreign keys referencing `customer_chains` (read-only)
--         Must return 0 rows before dropping `customer_chains`.
-- ============================================================================
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = DATABASE()
  AND REFERENCED_TABLE_NAME = 'customer_chains';

-- Verify `customer_groups` exists and its primary key is INT
SHOW CREATE TABLE customer_groups;

-- ============================================================================
-- STEP 2: Drop legacy `customer_chains` table (ONLY after Step 1 returns 0 rows)
-- ============================================================================
DROP TABLE IF EXISTS customer_chains;

-- ============================================================================
-- STEP 3: Create the fresh `chains` table
-- ============================================================================
CREATE TABLE IF NOT EXISTS chains (
    chain_id INT NOT NULL AUTO_INCREMENT,
    company_name VARCHAR(255) NOT NULL,
    gstn_no VARCHAR(15) NOT NULL,
    group_id INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (chain_id),
    UNIQUE KEY uk_chains_gstn_no (gstn_no),
    CONSTRAINT fk_chains_group_id
        FOREIGN KEY (group_id) REFERENCES customer_groups (group_id)
);

-- ============================================================================
-- STEP 4: Verify schema and confirm protected tables are intact
-- ============================================================================
SHOW TABLES;
SHOW CREATE TABLE chains;
SELECT COUNT(*) AS users_count FROM users;
SELECT COUNT(*) AS groups_count FROM customer_groups;
SELECT COUNT(*) AS chains_count FROM chains;
