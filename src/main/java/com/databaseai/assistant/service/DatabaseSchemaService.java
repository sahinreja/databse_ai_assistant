
package com.databaseai.assistant.service;

import com.databaseai.assistant.dto.schema.ColumnSchema;
import com.databaseai.assistant.dto.schema.DatabaseSchemaResponse;
import com.databaseai.assistant.dto.schema.ForeignKeySchema;
import com.databaseai.assistant.dto.schema.TableSchema;

import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class DatabaseSchemaService {

    private static final String TARGET_SCHEMA = "public";

    private final DataSource dataSource;

    public DatabaseSchemaService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public DatabaseSchemaResponse getDatabaseSchema() {

        try (Connection connection = dataSource.getConnection()) {

            DatabaseMetaData metadata = connection.getMetaData();

            String databaseName = connection.getCatalog();
            String databaseType = metadata.getDatabaseProductName();
            String databaseVersion = metadata.getDatabaseProductVersion();

            List<TableSchema> tables = new ArrayList<>();

            // Step 1: Find all tables in public schema
            try (ResultSet tableResultSet = metadata.getTables(
                    databaseName,
                    TARGET_SCHEMA,
                    "%",
                    new String[]{"TABLE"}
            )) {

                while (tableResultSet.next()) {

                    String schemaName =
                            tableResultSet.getString("TABLE_SCHEM");

                    String tableName =
                            tableResultSet.getString("TABLE_NAME");

                    // Step 2: Find primary key columns
                    Set<String> primaryKeys =
                            getPrimaryKeys(metadata, databaseName,
                                    schemaName, tableName);

                    // Step 3: Find columns
                    List<ColumnSchema> columns =
                            getColumns(metadata, databaseName,
                                    schemaName, tableName, primaryKeys);

                    List<ForeignKeySchema> foreignKeySchemaList =
                            getForeignKeys(
                                    metadata,
                                    databaseName,
                                    schemaName,
                                    tableName
                            );

                    tables.add(new TableSchema(
                            schemaName,
                            tableName,
                            columns,
                            foreignKeySchemaList
                    ));
                }
            }

            return new DatabaseSchemaResponse(
                    databaseName,
                    databaseType,
                    databaseVersion,
                    tables
            );

        } catch (SQLException ex) {

            throw new IllegalStateException(
                    "Unable to retrieve PostgreSQL database schema",
                    ex
            );
        }
    }

    private Set<String> getPrimaryKeys(
            DatabaseMetaData metadata,
            String databaseName,
            String schemaName,
            String tableName) throws SQLException {

        Set<String> primaryKeys = new HashSet<>();

        try (ResultSet resultSet = metadata.getPrimaryKeys(
                databaseName,
                schemaName,
                tableName
        )) {

            while (resultSet.next()) {
                primaryKeys.add(
                        resultSet.getString("COLUMN_NAME")
                                .toLowerCase(Locale.ROOT)
                );
            }
        }

        return primaryKeys;
    }

    private List<ColumnSchema> getColumns(
            DatabaseMetaData metadata,
            String databaseName,
            String schemaName,
            String tableName,
            Set<String> primaryKeys) throws SQLException {

        List<ColumnSchema> columns = new ArrayList<>();

        try (ResultSet resultSet = metadata.getColumns(
                databaseName,
                schemaName,
                tableName,
                "%"
        )) {

            while (resultSet.next()) {

                String columnName =
                        resultSet.getString("COLUMN_NAME");

                String dataType =
                        resultSet.getString("TYPE_NAME");

                int columnSize =
                        resultSet.getInt("COLUMN_SIZE");

                boolean nullable =
                        resultSet.getInt("NULLABLE")
                                != DatabaseMetaData.columnNoNulls;

                boolean primaryKey = primaryKeys.contains(
                        columnName.toLowerCase(Locale.ROOT)
                );

                columns.add(new ColumnSchema(
                        columnName,
                        dataType,
                        columnSize,
                        nullable,
                        primaryKey
                ));
            }
        }

        return columns;
    }

    private List<ForeignKeySchema> getForeignKeys(
            DatabaseMetaData metadata,
            String databaseName,
            String schemaName,
            String tableName
    ) throws SQLException {

        List<ForeignKeySchema> foreignKeys = new ArrayList<>();

        try (ResultSet resultSet = metadata.getImportedKeys(
                databaseName,
                schemaName,
                tableName
        )) {

            while (resultSet.next()) {

                ForeignKeySchema foreignKey = new ForeignKeySchema(
                        resultSet.getString("FK_NAME"),
                        resultSet.getString("FKCOLUMN_NAME"),
                        resultSet.getString("PKTABLE_SCHEM"),
                        resultSet.getString("PKTABLE_NAME"),
                        resultSet.getString("PKCOLUMN_NAME"),
                        resultSet.getInt("KEY_SEQ"),
                        getReferentialRule(
                                resultSet.getShort("UPDATE_RULE")
                        ),
                        getReferentialRule(
                                resultSet.getShort("DELETE_RULE")
                        )
                );

                foreignKeys.add(foreignKey);
            }
        }

        return foreignKeys;
    }


    private String getReferentialRule(short rule) {

        return switch (rule) {

            case DatabaseMetaData.importedKeyCascade ->
                    "CASCADE";

            case DatabaseMetaData.importedKeyRestrict ->
                    "RESTRICT";

            case DatabaseMetaData.importedKeySetNull ->
                    "SET NULL";

            case DatabaseMetaData.importedKeyNoAction ->
                    "NO ACTION";

            case DatabaseMetaData.importedKeySetDefault ->
                    "SET DEFAULT";

            default -> "UNKNOWN";
        };
    }
}
