package com.databaseai.assistant.dto.schema;

public record SchemaContextResponse(
        String context,
        int characterCount,
        int estimatedTokenCount
) {
}
