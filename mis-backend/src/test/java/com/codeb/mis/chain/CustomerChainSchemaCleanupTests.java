package com.codeb.mis.chain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.sql.DataSource;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

class CustomerChainSchemaCleanupTests {

    @Test
    void copiesLegacyChainNameIntoCompanyNameAndDropsLegacyColumnWhenBothExist() throws Exception {
        DataSource dataSource = createH2DataSource("chain_cleanup_both");
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE customer_chains (
                        chain_id INT AUTO_INCREMENT PRIMARY KEY,
                        chain_name VARCHAR(255) NOT NULL,
                        company_name VARCHAR(255),
                        gstn_no VARCHAR(15) NOT NULL,
                        group_id INT NOT NULL,
                        is_active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at DATETIME(6) NOT NULL,
                        updated_at DATETIME(6) NOT NULL
                    )
                    """);
            stmt.execute("""
                    INSERT INTO customer_chains (chain_name, company_name, gstn_no, group_id, is_active, created_at, updated_at)
                    VALUES ('Legacy Co', NULL, '27AABCU9603R1ZM', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """);
        }

        new CustomerChainSchemaCleanup(dataSource).run(null);

        assertFalse(hasColumn(dataSource, "chain_name"));
        assertTrue(hasColumn(dataSource, "company_name"));

        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("SELECT company_name FROM customer_chains WHERE chain_id = 1")) {
                assertTrue(rs.next());
                assertEquals("Legacy Co", rs.getString(1));
            }
            // Insert without chain_name now succeeds
            stmt.execute("""
                    INSERT INTO customer_chains (company_name, gstn_no, group_id, is_active, created_at, updated_at)
                    VALUES ('New Co', '29ABCDE1234F1Z5', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """);
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM customer_chains")) {
                assertTrue(rs.next());
                assertEquals(2, rs.getInt(1));
            }
        }
    }

    @Test
    void renamesLegacyChainNameToCompanyNameWhenTargetColumnDoesNotExist() throws Exception {
        DataSource dataSource = createH2DataSource("chain_cleanup_rename");
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE customer_chains (
                        chain_id INT AUTO_INCREMENT PRIMARY KEY,
                        chain_name VARCHAR(255) NOT NULL,
                        gstn_no VARCHAR(15) NOT NULL,
                        group_id INT NOT NULL,
                        is_active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at DATETIME(6) NOT NULL,
                        updated_at DATETIME(6) NOT NULL
                    )
                    """);
            stmt.execute("""
                    INSERT INTO customer_chains (chain_name, gstn_no, group_id, is_active, created_at, updated_at)
                    VALUES ('Renamed Co', '27AABCU9603R1ZM', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """);
        }

        new CustomerChainSchemaCleanup(dataSource).run(null);

        assertFalse(hasColumn(dataSource, "chain_name"));
        assertTrue(hasColumn(dataSource, "company_name"));

        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT company_name FROM customer_chains WHERE chain_id = 1")) {
            assertTrue(rs.next());
            assertEquals("Renamed Co", rs.getString(1));
        }
    }

    @Test
    void doesNothingWhenLegacyChainNameIsAbsent() throws Exception {
        DataSource dataSource = createH2DataSource("chain_cleanup_noop");
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE customer_chains (
                        chain_id INT AUTO_INCREMENT PRIMARY KEY,
                        company_name VARCHAR(255) NOT NULL,
                        gstn_no VARCHAR(15) NOT NULL,
                        group_id INT NOT NULL,
                        is_active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at DATETIME(6) NOT NULL,
                        updated_at DATETIME(6) NOT NULL
                    )
                    """);
        }

        new CustomerChainSchemaCleanup(dataSource).run(null);

        assertFalse(hasColumn(dataSource, "chain_name"));
        assertTrue(hasColumn(dataSource, "company_name"));
    }

    private DataSource createH2DataSource(String dbName) {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + dbName + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    private boolean hasColumn(DataSource dataSource, String columnName) throws Exception {
        try (Connection conn = dataSource.getConnection();
                ResultSet cols = conn.getMetaData().getColumns(conn.getCatalog(), conn.getSchema(), "%", "%")) {
            while (cols.next()) {
                if ("customer_chains".equalsIgnoreCase(cols.getString("TABLE_NAME"))
                        && columnName.equalsIgnoreCase(cols.getString("COLUMN_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }
}
