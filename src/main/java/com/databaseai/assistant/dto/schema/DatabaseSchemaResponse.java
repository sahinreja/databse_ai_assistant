package com.databaseai.assistant.dto.schema;

import java.util.List;

public record DatabaseSchemaResponse(
        String databaseName,
        String databaseType,
        String databaseVersion,
        List<TableSchema> tables

) {
}
