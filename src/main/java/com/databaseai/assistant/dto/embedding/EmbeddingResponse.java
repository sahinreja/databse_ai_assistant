package com.databaseai.assistant.dto.embedding;

public record EmbeddingResponse(
        String text,
        String model,
        int dimensions,
        float[] embedding
) {
}
