-- Reference SQL schema for fresh MySQL installs.
-- Project: MIS and Invoicing System
--
-- For migrating an EXISTING MySQL database from `customer_groups` -> `groups`
-- while preserving all `chains` records and relationships, use:
--   rename_customer_groups_to_groups.sql
--
-- Note: `GROUPS` is a reserved keyword in MySQL 8.0.2+, so always quote it with backticks: `groups`.
-- Note: `group_id` uses INT to match the existing CustomerGroup entity and `chains.group_id`.

-- 1. `groups` table (no normalized_name column)
CREATE TABLE IF NOT EXISTS `groups` (
    group_id INT NOT NULL AUTO_INCREMENT,
    group_name VARCHAR(255) NOT NULL,
    is_active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (group_id),
    UNIQUE KEY uk_groups_group_name (group_name)
);

-- 2. `chains` table linking Chain records to `groups`.group_id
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
        FOREIGN KEY (group_id) REFERENCES `groups` (group_id)
);
