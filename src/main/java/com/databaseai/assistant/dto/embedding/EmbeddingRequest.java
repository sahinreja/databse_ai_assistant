package com.databaseai.assistant.dto.embedding;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmbeddingRequest(
        @NotBlank(message = "Text can not be blank!")
        @Size(max = 4000)
        String text
) {
}
