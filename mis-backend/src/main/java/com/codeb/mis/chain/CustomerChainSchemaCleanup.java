package com.codeb.mis.chain;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Safely reconciles the legacy {@code chain_name} column on an existing
 * {@code customer_chains} table with {@code company_name} without dropping the
 * table or losing any existing rows.
 * Required because {@code spring.jpa.hibernate.ddl-auto=update} adds
 * {@code company_name} while leaving the old {@code chain_name NOT NULL} column
 * behind with no default value, causing {@code INSERT} statements (Add Company)
 * to fail with HTTP 503.
 */
@Component
public class CustomerChainSchemaCleanup implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(CustomerChainSchemaCleanup.class);
    private static final String TABLE_NAME = "customer_chains";
    private static final String LEGACY_COLUMN = "chain_name";
    private static final String TARGET_COLUMN = "company_name";

    private final DataSource dataSource;

    public CustomerChainSchemaCleanup(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            String catalog = connection.getCatalog();
            String schema = connection.getSchema();

            String resolvedTable = resolveTableName(metaData, catalog, schema);
            if (resolvedTable == null) {
                return;
            }

            String legacyCol = resolveColumnName(metaData, catalog, schema, resolvedTable, LEGACY_COLUMN);
            if (legacyCol == null) {
                return;
            }

            String targetCol = resolveColumnName(metaData, catalog, schema, resolvedTable, TARGET_COLUMN);
            boolean isMySqlFamily = isMySqlOrMariaDb(metaData);

            try (Statement statement = connection.createStatement()) {
                if (targetCol == null) {
                    // Only legacy chain_name exists: rename non-destructively to company_name
                    if (isMySqlFamily) {
                        statement.execute(
                                "ALTER TABLE `" + resolvedTable + "` CHANGE COLUMN `"
                                        + legacyCol + "` `company_name` VARCHAR(255) NOT NULL");
                    } else {
                        statement.execute(
                                "ALTER TABLE \"" + resolvedTable + "\" RENAME COLUMN \""
                                        + legacyCol + "\" TO company_name");
                    }
                    logger.info("Renamed legacy column {} to {} on {}", legacyCol, TARGET_COLUMN, resolvedTable);
                    return;
                }

                // Both chain_name and company_name exist: copy any missing values before dropping chain_name
                String tbl = quote(resolvedTable, isMySqlFamily);
                String leg = quote(legacyCol, isMySqlFamily);
                String tgt = quote(targetCol, isMySqlFamily);

                int copied = statement.executeUpdate(
                        "UPDATE " + tbl + " SET " + tgt + " = " + leg
                                + " WHERE (" + tgt + " IS NULL OR TRIM(" + tgt + ") = '') AND "
                                + leg + " IS NOT NULL");
                if (copied > 0) {
                    logger.info("Copied {} row(s) from {} to {} on {}", copied, legacyCol, targetCol, resolvedTable);
                }

                long uncopiedCount = 0;
                try (ResultSet rs = statement.executeQuery(
                        "SELECT COUNT(*) FROM " + tbl
                                + " WHERE (" + tgt + " IS NULL OR TRIM(" + tgt + ") = '') AND "
                                + leg + " IS NOT NULL")) {
                    if (rs.next()) {
                        uncopiedCount = rs.getLong(1);
                    }
                }

                if (uncopiedCount > 0) {
                    logger.warn(
                            "Skipped dropping legacy column {} on {} because {} row(s) still lack {}.",
                            legacyCol,
                            resolvedTable,
                            uncopiedCount,
                            targetCol);
                    return;
                }

                statement.execute("ALTER TABLE " + tbl + " DROP COLUMN " + leg);
                logger.info("Dropped legacy column {} from {}", legacyCol, resolvedTable);
            }
        } catch (SQLException exception) {
            logger.warn(
                    "Could not reconcile legacy column {} on {}. Run chain_management_schema.sql manually if Save Company fails with 503.",
                    LEGACY_COLUMN,
                    TABLE_NAME,
                    exception);
        }
    }

    private String quote(String identifier, boolean isMySqlFamily) {
        return isMySqlFamily ? "`" + identifier + "`" : "\"" + identifier + "\"";
    }

    private String resolveTableName(DatabaseMetaData metaData, String catalog, String schema) throws SQLException {
        try (ResultSet tables = metaData.getTables(catalog, schema, "%", new String[] { "TABLE" })) {
            while (tables.next()) {
                String name = tables.getString("TABLE_NAME");
                if (TABLE_NAME.equalsIgnoreCase(name)) {
                    return name;
                }
            }
        }
        return null;
    }

    private String resolveColumnName(
            DatabaseMetaData metaData,
            String catalog,
            String schema,
            String tableName,
            String expectedColumn) throws SQLException {
        try (ResultSet columns = metaData.getColumns(catalog, schema, tableName, "%")) {
            while (columns.next()) {
                String name = columns.getString("COLUMN_NAME");
                if (expectedColumn.equalsIgnoreCase(name)) {
                    return name;
                }
            }
        }
        return null;
    }

    private boolean isMySqlOrMariaDb(DatabaseMetaData metaData) throws SQLException {
        String productName = metaData.getDatabaseProductName();
        if (productName == null) {
            return false;
        }
        String normalized = productName.toLowerCase(Locale.ROOT);
        return normalized.contains("mysql") || normalized.contains("mariadb");
    }
}
