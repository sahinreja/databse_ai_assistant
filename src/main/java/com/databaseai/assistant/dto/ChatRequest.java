package com.databaseai.assistant.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank(message = "Question can not be blank!")
        String question
) {
}
