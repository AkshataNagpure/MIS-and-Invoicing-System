package com.codeb.mis.group;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.sql.DataSource;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

class CustomerGroupSchemaCleanupTests {

    @Test
    void dropsLegacyNormalizedNameColumnAndIndexWhilePreservingRows() throws Exception {
        DataSource dataSource = createH2DataSource("cleanup_legacy_test");
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE customer_groups (
                        group_id INT AUTO_INCREMENT PRIMARY KEY,
                        group_name VARCHAR(255) NOT NULL,
                        normalized_name VARCHAR(255) NOT NULL,
                        is_active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at DATETIME(6) NOT NULL,
                        updated_at DATETIME(6) NOT NULL,
                        CONSTRAINT uk_customer_groups_group_name UNIQUE (group_name),
                        CONSTRAINT uk_customer_groups_name UNIQUE (normalized_name)
                    )
                    """);
            stmt.execute("""
                    INSERT INTO customer_groups (group_name, normalized_name, is_active, created_at, updated_at)
                    VALUES ('Existing Group', 'existing group', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """);
        }

        new CustomerGroupSchemaCleanup(dataSource).run(null);

        assertFalse(hasColumn(dataSource, "normalized_name"));
        assertTrue(hasColumn(dataSource, "group_name"));

        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            // Existing row is preserved
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*), MAX(group_name) FROM customer_groups")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
                assertEquals("Existing Group", rs.getString(2));
            }
            // New inserts without normalized_name succeed
            stmt.execute("""
                    INSERT INTO customer_groups (group_name, is_active, created_at, updated_at)
                    VALUES ('New Group', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """);
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM customer_groups")) {
                assertTrue(rs.next());
                assertEquals(2, rs.getInt(1));
            }
        }

        // Re-running cleanup is a safe no-op
        new CustomerGroupSchemaCleanup(dataSource).run(null);
        assertFalse(hasColumn(dataSource, "normalized_name"));
    }

    @Test
    void doesNothingWhenNormalizedNameColumnIsAbsent() throws Exception {
        DataSource dataSource = createH2DataSource("cleanup_noop_test");
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE customer_groups (
                        group_id INT AUTO_INCREMENT PRIMARY KEY,
                        group_name VARCHAR(255) NOT NULL,
                        is_active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at DATETIME(6) NOT NULL,
                        updated_at DATETIME(6) NOT NULL,
                        CONSTRAINT uk_customer_groups_group_name UNIQUE (group_name)
                    )
                    """);
        }

        new CustomerGroupSchemaCleanup(dataSource).run(null);

        assertFalse(hasColumn(dataSource, "normalized_name"));
        assertTrue(hasColumn(dataSource, "group_name"));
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
                if ("customer_groups".equalsIgnoreCase(cols.getString("TABLE_NAME"))
                        && columnName.equalsIgnoreCase(cols.getString("COLUMN_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }
}
