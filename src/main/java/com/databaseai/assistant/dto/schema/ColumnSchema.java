package com.databaseai.assistant.dto.schema;

public record ColumnSchema(
        String columnName,
        String dataType,
        int columnSize,
        boolean nullable,
        boolean primaryKey
) {
}
