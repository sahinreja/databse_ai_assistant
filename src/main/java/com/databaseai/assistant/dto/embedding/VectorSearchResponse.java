package com.databaseai.assistant.dto.embedding;

import java.util.Map;

public record VectorSearchResponse(
        String id,
        String content,
        Double score,
        Map<String, Object> metadata
) {
}
