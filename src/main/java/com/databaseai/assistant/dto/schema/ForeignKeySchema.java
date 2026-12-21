package com.databaseai.assistant.dto.schema;

public record ForeignKeySchema(
        String constraintName,
        String columnName,
        String referencedSchema,
        String referencedTable,
        String referencedColumn,
        int keySequence,
        String updateRule,
        String deleteRule
) {
}
