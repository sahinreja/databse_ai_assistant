package com.databaseai.assistant.dto.schema;

import java.time.Instant;

public record SchemaIngestionResponse (
        int totalDocument,
        int insertedDocument,
        int updatedDocument,
        int skippedDocument,
        long durationMs,
        Instant completedAt
){
}
