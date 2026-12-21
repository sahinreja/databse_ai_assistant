package com.databaseai.assistant.dto.schema;

import java.util.List;

public record TableSchema(
        String schemaName,
        String tableName,
        List<ColumnSchema> columns,
        List<ForeignKeySchema> foreignKeys
) {
}
