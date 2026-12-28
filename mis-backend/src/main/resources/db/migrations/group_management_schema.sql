-- Reference SQL migration for existing MySQL databases (non-destructive).
-- This application uses spring.jpa.hibernate.ddl-auto=update without Flyway/Liquibase,
-- so run the upgrade statements manually in a maintenance window only if upgrading an
-- existing MySQL database created before this revision.
--
-- Safe: preserves all existing rows and never drops tables or deletes records.

-- 1. Ensure customer_groups exists with the expected schema (fresh install).
-- Uses MySQL default case-insensitive collation (e.g. utf8mb4_0900_ai_ci / utf8mb4_unicode_ci)
-- so UNIQUE (group_name) enforces case-insensitive uniqueness without a normalized_name column.
CREATE TABLE IF NOT EXISTS customer_groups (
    group_id INT NOT NULL AUTO_INCREMENT,
    group_name VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (group_id),
    UNIQUE KEY uk_customer_groups_group_name (group_name)
);

-- 2. Upgrade existing customer_groups created in an earlier revision:
-- Inspect current table definition first:
--   SHOW CREATE TABLE customer_groups;
--
-- If group_id is BIGINT and no foreign key references it yet:
--   ALTER TABLE customer_groups MODIFY COLUMN group_id INT NOT NULL AUTO_INCREMENT;
--
-- If uk_customer_groups_group_name does not exist yet:
--   ALTER TABLE customer_groups ADD CONSTRAINT uk_customer_groups_group_name UNIQUE (group_name);
--
-- Remove legacy normalized_name column and its unique index (if present):
--   ALTER TABLE customer_groups DROP INDEX uk_customer_groups_name;
--   ALTER TABLE customer_groups DROP COLUMN normalized_name;

-- 3. `chains` table linking Chain records to customer_groups.group_id.
-- Run after confirming customer_groups.group_id is INT.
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
