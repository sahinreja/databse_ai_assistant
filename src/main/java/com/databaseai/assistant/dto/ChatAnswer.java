package com.databaseai.assistant.dto;

import java.util.List;
import java.util.Map;

public record ChatAnswer(
        String sql,
        List<Map<String, Object>> data,
        int rowCount,
        String answer
) {
}
