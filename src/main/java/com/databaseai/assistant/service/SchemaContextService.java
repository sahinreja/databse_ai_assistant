package com.databaseai.assistant.service;

import com.databaseai.assistant.dto.schema.ColumnSchema;
import com.databaseai.assistant.dto.schema.DatabaseSchemaResponse;
import com.databaseai.assistant.dto.schema.ForeignKeySchema;
import com.databaseai.assistant.dto.schema.TableSchema;

import com.databaseai.assistant.security.TableAccessPolicy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class SchemaContextService {

    private final DatabaseSchemaService databaseSchemaService;
    private final TableAccessPolicy tableAccessPolicy;

    public SchemaContextService(
            DatabaseSchemaService databaseSchemaService, TableAccessPolicy tableAccessPolicy
    ) {
        this.databaseSchemaService = databaseSchemaService;
        this.tableAccessPolicy = tableAccessPolicy;
    }

    public String generateSchemaContext() {

        DatabaseSchemaResponse databaseSchema =
                databaseSchemaService.getDatabaseSchema();

        List<TableSchema> authorizedTables = databaseSchema.tables()
                .stream()
                .filter(tableSchema -> tableAccessPolicy.isAllowed(
                        tableSchema.schemaName(),
                        tableSchema.tableName()
                )).toList();

        StringBuilder context = new StringBuilder();

        context.append("DATABASE: ")
                .append(databaseSchema.databaseName())
                .append("\n");

        context.append("DATABASE TYPE: ")
                .append(databaseSchema.databaseType())
                .append("\n");

        context.append("TOTAL TABLES: ")
                .append(databaseSchema.tables().size())
                .append("\n\n");

        for (TableSchema table : authorizedTables) {

            appendTable(context, table);
        }

        return context.toString().strip();
    }

    private void appendTable(
            StringBuilder context,
            TableSchema table
    ) {

        context.append("TABLE: ")
                .append(table.schemaName())
                .append(".")
                .append(table.tableName())
                .append("\n");

        context.append("COLUMNS:\n");

        for (ColumnSchema column : table.columns()) {

            appendColumn(context, column);
        }

        appendForeignKeys(context, table.foreignKeys());

        context.append("\n");
    }

    private void appendColumn(
            StringBuilder context,
            ColumnSchema column
    ) {

        context.append("  - ")
                .append(column.columnName())
                .append(": ")
                .append(formatDataType(column));

        List<String> constraints = new ArrayList<>();

        if (column.primaryKey()) {
            constraints.add("PRIMARY KEY");
        }

        if (!column.nullable()) {
            constraints.add("NOT NULL");
        }

        if (!constraints.isEmpty()) {

            context.append(" [")
                    .append(String.join(", ", constraints))
                    .append("]");
        }

        context.append("\n");
    }

    private void appendForeignKeys(
            StringBuilder context,
            List<ForeignKeySchema> foreignKeys
    ) {

        if (foreignKeys.isEmpty()) {
            return;
        }

        context.append("FOREIGN KEYS:\n");

        foreignKeys.stream()
                .filter(
                        foreignKey ->
                                tableAccessPolicy.isAllowed(
                                        foreignKey.referencedSchema(),
                                        foreignKey.referencedTable()
                                )
                )
                .sorted(
                        Comparator.comparing(
                                ForeignKeySchema::constraintName,
                                Comparator.nullsFirst(
                                        Comparator.naturalOrder()
                                )
                        ).thenComparingInt(
                                ForeignKeySchema::keySequence
                        )
                )
                .forEach(foreignKey -> {

                    context.append("  - ")
                            .append(foreignKey.constraintName())
                            .append(": ")
                            .append(foreignKey.columnName())
                            .append(" -> ")
                            .append(foreignKey.referencedSchema())
                            .append(".")
                            .append(foreignKey.referencedTable())
                            .append(".")
                            .append(foreignKey.referencedColumn())
                            .append(" [KEY SEQUENCE: ")
                            .append(foreignKey.keySequence())
                            .append("]")
                            .append("\n");
                });
    }

    private String formatDataType(ColumnSchema column) {

        String dataType = column.dataType();

        if (("varchar".equalsIgnoreCase(dataType)
                || "bpchar".equalsIgnoreCase(dataType)
                || "char".equalsIgnoreCase(dataType))
                && column.columnSize() > 0
                && column.columnSize() < Integer.MAX_VALUE) {

            return dataType + "(" + column.columnSize() + ")";
        }

        return dataType;
    }

    public String generateTableContext(TableSchema tableSchema){
        if(!tableAccessPolicy.isAllowed(tableSchema.schemaName(), tableSchema.tableName())){
            throw new IllegalArgumentException(
                    "Unauthorized table: "
                            + tableSchema.schemaName()
                            + "."
                            + tableSchema.tableName()
            );
        }

        StringBuilder context = new StringBuilder();

        appendTable(context, tableSchema);

        return context.toString().strip();
    }
}