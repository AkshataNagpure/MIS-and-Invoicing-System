-- Safe, non-destructive reference SQL migration for Assignment 3: Chain / Company Management.
-- DO NOT run this on production without explicit approval and a verified database backup.
-- Never drops, truncates, or recreates customer_groups or customer_chains.
--
-- This application uses spring.jpa.hibernate.ddl-auto=update without Flyway/Liquibase,
-- so inspect the live database FIRST and apply the applicable upgrade statements manually
-- in a maintenance window BEFORE deploying the updated backend if customer_chains already exists.

-- ============================================================================
-- STEP 0: Inspect existing schema and data BEFORE making any change (read-only)
-- ============================================================================
-- SHOW CREATE TABLE customer_groups;
-- SHOW CREATE TABLE customer_chains;
-- SELECT COUNT(*) AS group_count FROM customer_groups;
-- SELECT COUNT(*) AS chain_count FROM customer_chains;
--
-- Check for orphan group_id references (must return 0 rows before adding FK):
-- SELECT c.* FROM customer_chains c
--   LEFT JOIN customer_groups g ON c.group_id = g.group_id
--  WHERE g.group_id IS NULL;
--
-- Check for duplicate or invalid GSTN values (if gstn_no already exists):
-- SELECT gstn_no, COUNT(*) AS cnt FROM customer_chains
--  GROUP BY gstn_no HAVING cnt > 1;
-- SELECT chain_id, gstn_no FROM customer_chains
--  WHERE gstn_no IS NULL
--     OR gstn_no NOT REGEXP '^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$';

-- ============================================================================
-- OPTION A: Fresh table creation (if customer_chains does not exist yet)
-- ============================================================================
CREATE TABLE IF NOT EXISTS customer_chains (
    chain_id INT NOT NULL AUTO_INCREMENT,
    company_name VARCHAR(255) NOT NULL,
    gstn_no VARCHAR(15) NOT NULL,
    group_id INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (chain_id),
    UNIQUE KEY uk_customer_chains_gstn_no (gstn_no),
    CONSTRAINT fk_customer_chains_group_id
        FOREIGN KEY (group_id) REFERENCES customer_groups (group_id)
);

-- ============================================================================
-- OPTION B: Non-destructive upgrade for an existing customer_chains table
--           created in Assignment 2 (chain_id, chain_name, group_id, is_active,
--           created_at, updated_at — without gstn_no)
-- ============================================================================
-- Run each statement individually after checking SHOW CREATE TABLE customer_chains;

-- B1. If ONLY chain_name exists (company_name not yet added):
--     Rename chain_name -> company_name (preserves all existing values and chain_id):
-- ALTER TABLE customer_chains
--   CHANGE COLUMN chain_name company_name VARCHAR(255) NOT NULL;
--
-- B1-alt. If BOTH chain_name AND company_name already exist (because Hibernate ddl-auto=update
--         added company_name while leaving the legacy chain_name NOT NULL column behind):
--   UPDATE customer_chains
--      SET company_name = chain_name
--    WHERE (company_name IS NULL OR TRIM(company_name) = '')
--      AND chain_name IS NOT NULL;
--   -- Confirm 0 rows are still missing company_name before dropping chain_name:
--   SELECT COUNT(*) FROM customer_chains
--    WHERE company_name IS NULL OR TRIM(company_name) = '';
--   ALTER TABLE customer_chains DROP COLUMN chain_name;

-- B2. Add gstn_no as NULLABLE first so existing rows are not broken or fabricated:
-- ALTER TABLE customer_chains
--   ADD COLUMN gstn_no VARCHAR(15) NULL AFTER company_name;

-- B3. If customer_chains already has rows, backfill REAL unique 15-character GSTINs
--     for every existing row before enforcing NOT NULL + UNIQUE:
-- UPDATE customer_chains SET gstn_no = '<REAL_15_CHAR_GSTIN>' WHERE chain_id = <id>;

-- B4. Confirm 0 NULL/blank/duplicate/invalid rows (must return 0):
-- SELECT COUNT(*) FROM customer_chains WHERE gstn_no IS NULL OR TRIM(gstn_no) = '';
-- SELECT gstn_no, COUNT(*) FROM customer_chains GROUP BY gstn_no HAVING COUNT(*) > 1;

-- B5. Enforce NOT NULL and UNIQUE constraint on gstn_no:
-- ALTER TABLE customer_chains
--   MODIFY COLUMN gstn_no VARCHAR(15) NOT NULL;
-- ALTER TABLE customer_chains
--   ADD CONSTRAINT uk_customer_chains_gstn_no UNIQUE (gstn_no);

-- B6. Ensure group_id foreign key exists (only after confirming 0 orphan rows in Step 0):
-- ALTER TABLE customer_chains
--   ADD CONSTRAINT fk_customer_chains_group_id
--   FOREIGN KEY (group_id) REFERENCES customer_groups (group_id);

-- B7. Verify final schema and row preservation:
-- SHOW CREATE TABLE customer_chains;
-- SELECT chain_id, company_name, gstn_no, group_id, is_active, created_at, updated_at
--   FROM customer_chains;
