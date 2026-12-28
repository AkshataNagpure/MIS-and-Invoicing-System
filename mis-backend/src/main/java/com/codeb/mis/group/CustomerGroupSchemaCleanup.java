package com.codeb.mis.group;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Removes the legacy {@code normalized_name} column (and its unique index) from an
 * existing {@code customer_groups} table without dropping the table or losing data.
 * Required because {@code spring.jpa.hibernate.ddl-auto=update} does not drop
 * removed columns automatically, leaving a {@code NOT NULL} column with no default
 * value that causes {@code INSERT} statements (Add Group) to fail with HTTP 503.
 */
@Component
public class CustomerGroupSchemaCleanup implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(CustomerGroupSchemaCleanup.class);
    private static final String TABLE_NAME = "customer_groups";
    private static final String LEGACY_COLUMN = "normalized_name";
    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("[A-Za-z0-9_]+");

    private final DataSource dataSource;

    public CustomerGroupSchemaCleanup(DataSource dataSource) {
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

            String resolvedColumn = resolveColumnName(metaData, catalog, schema, resolvedTable);
            if (resolvedColumn == null) {
                return;
            }

            boolean isMySqlFamily = isMySqlOrMariaDb(metaData);
            Set<String> legacyIndexes = findIndexesForColumn(metaData, catalog, schema, resolvedTable, resolvedColumn);

            try (Statement statement = connection.createStatement()) {
                if (isMySqlFamily) {
                    for (String indexName : legacyIndexes) {
                        if (!SAFE_IDENTIFIER.matcher(indexName).matches()) {
                            logger.warn("Skipping index drop with unexpected identifier name on {}", resolvedTable);
                            continue;
                        }
                        statement.execute("ALTER TABLE `" + resolvedTable + "` DROP INDEX `" + indexName + "`");
                        logger.info("Dropped legacy index {} from {}", indexName, resolvedTable);
                    }
                    statement.execute("ALTER TABLE `" + resolvedTable + "` DROP COLUMN `" + resolvedColumn + "`");
                } else {
                    statement.execute("ALTER TABLE \"" + resolvedTable + "\" DROP COLUMN \"" + resolvedColumn + "\"");
                }
                logger.info("Dropped legacy column {} from {}", resolvedColumn, resolvedTable);
            }
        } catch (SQLException exception) {
            logger.warn(
                    "Could not remove legacy column {} from {}. Run the manual SQL migration if Add Group fails with 503.",
                    LEGACY_COLUMN,
                    TABLE_NAME,
                    exception);
        }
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
            String tableName) throws SQLException {
        try (ResultSet columns = metaData.getColumns(catalog, schema, tableName, "%")) {
            while (columns.next()) {
                String name = columns.getString("COLUMN_NAME");
                if (LEGACY_COLUMN.equalsIgnoreCase(name)) {
                    return name;
                }
            }
        }
        return null;
    }

    private Set<String> findIndexesForColumn(
            DatabaseMetaData metaData,
            String catalog,
            String schema,
            String tableName,
            String columnName) throws SQLException {
        Set<String> indexes = new LinkedHashSet<>();
        try (ResultSet indexInfo = metaData.getIndexInfo(catalog, schema, tableName, false, false)) {
            while (indexInfo.next()) {
                String indexName = indexInfo.getString("INDEX_NAME");
                String indexedColumn = indexInfo.getString("COLUMN_NAME");
                if (indexName != null
                        && !"PRIMARY".equalsIgnoreCase(indexName)
                        && columnName.equalsIgnoreCase(indexedColumn)) {
                    indexes.add(indexName);
                }
            }
        }
        return indexes;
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
