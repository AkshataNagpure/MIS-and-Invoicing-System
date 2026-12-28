-- Safe, ordered SQL Migration: Replace `customer_groups` with `groups`
-- Project: MIS and Invoicing System
--
-- IMPORTANT:
--   1. Back up your MySQL database BEFORE running any statement below:
--        mysqldump -u <user> -p <database_name> > backup_before_groups_migration.sql
--   2. `GROUPS` is a reserved keyword in MySQL 8.0.2+, so ALWAYS wrap it in backticks: `groups`.
--   3. Uses `group_id INT` to match the existing CustomerGroup entity and `chains.group_id`
--      foreign key column type (MySQL forbids INT <-> BIGINT foreign keys).
--   4. Does NOT drop, truncate, or recreate `users` or `chains`.
--   5. Does NOT introduce a `normalized_name` column.
--   6. Test on LOCAL MySQL first. Do NOT run on live Render DB without explicit approval.

-- ============================================================================
-- STEP 1: Analyze existing database (read-only)
-- ============================================================================
SHOW CREATE TABLE customer_groups;
SHOW CREATE TABLE chains;

SELECT COUNT(*) AS users_count FROM users;
SELECT COUNT(*) AS old_groups_count FROM customer_groups;
SELECT COUNT(*) AS chains_count FROM chains;

-- Check ALL tables that currently reference `customer_groups` (note exact CONSTRAINT_NAME)
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = DATABASE()
  AND REFERENCED_TABLE_NAME = 'customer_groups';

-- Verify no orphan `chains.group_id` values exist (MUST return 0 rows)
SELECT c.*
FROM chains c
LEFT JOIN customer_groups g ON c.group_id = g.group_id
WHERE g.group_id IS NULL;

-- ============================================================================
-- STEP 2: Create the new `groups` table (preserving exact existing column types)
-- ============================================================================
CREATE TABLE IF NOT EXISTS `groups` (
    group_id INT NOT NULL AUTO_INCREMENT,
    group_name VARCHAR(255) NOT NULL,
    is_active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (group_id),
    UNIQUE KEY uk_groups_group_name (group_name)
);

-- ============================================================================
-- STEP 3: Copy all existing Group records while preserving IDs and timestamps
-- ============================================================================
INSERT INTO `groups` (group_id, group_name, is_active, created_at, updated_at)
SELECT group_id, group_name, is_active, created_at, updated_at
FROM customer_groups
ORDER BY group_id;

-- Keep AUTO_INCREMENT ahead of the highest copied group_id (optional safety check)
-- SELECT COALESCE(MAX(group_id), 0) + 1 AS next_group_id FROM `groups`;

-- ============================================================================
-- STEP 4: Verify copied Group data and `chains` relationships BEFORE switching FK
-- ============================================================================
-- Counts MUST match:
SELECT
    (SELECT COUNT(*) FROM customer_groups) AS old_groups_count,
    (SELECT COUNT(*) FROM `groups`) AS new_groups_count;

-- Row-by-row mismatch check (MUST return 0 rows):
SELECT old_g.*
FROM customer_groups old_g
LEFT JOIN `groups` new_g
  ON new_g.group_id = old_g.group_id
 AND new_g.group_name = old_g.group_name
 AND new_g.is_active = old_g.is_active
 AND new_g.created_at = old_g.created_at
 AND new_g.updated_at = old_g.updated_at
WHERE new_g.group_id IS NULL;

-- Verify every `chains.group_id` exists in the new `groups` table (MUST return 0 rows):
SELECT c.chain_id, c.company_name, c.group_id
FROM chains c
LEFT JOIN `groups` g ON c.group_id = g.group_id
WHERE g.group_id IS NULL;

-- ============================================================================
-- STEP 5: Update `chains.group_id` foreign key to reference `groups(group_id)`
--         WITHOUT dropping, truncating, or recreating `chains`.
--         Replace `fk_chains_group_id` below if Step 1 showed a different constraint name.
-- ============================================================================
ALTER TABLE chains
    DROP FOREIGN KEY fk_chains_group_id;

ALTER TABLE chains
    ADD CONSTRAINT fk_chains_group_id
    FOREIGN KEY (group_id) REFERENCES `groups` (group_id);

-- Verify `chains` records and FK are intact:
SELECT COUNT(*) AS chains_count_after_fk_update FROM chains;
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'chains'
  AND REFERENCED_TABLE_NAME IS NOT NULL;

-- Check that NO other table still references `customer_groups` (MUST return 0 rows):
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = DATABASE()
  AND REFERENCED_TABLE_NAME = 'customer_groups';

-- ============================================================================
-- STEP 6: Remove old `customer_groups` table (ONLY after ALL checks above pass)
-- ============================================================================
DROP TABLE customer_groups;

-- ============================================================================
-- STEP 7: Final verification
-- ============================================================================
SHOW TABLES;
SHOW CREATE TABLE `groups`;
SHOW CREATE TABLE chains;
SELECT COUNT(*) AS users_count FROM users;
SELECT COUNT(*) AS groups_count FROM `groups`;
SELECT COUNT(*) AS chains_count FROM chains;
SELECT c.chain_id, c.company_name, c.gstn_no, c.group_id, g.group_name, c.is_active
FROM chains c
INNER JOIN `groups` g ON c.group_id = g.group_id
ORDER BY c.chain_id;
