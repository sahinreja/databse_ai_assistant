package com.databaseai.assistant.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TableAccessPolicy {
    private final Set<String> allowedTables;

    public TableAccessPolicy(
            @Value("${app.ai.allowed-tables}")
            String configuredTables) {
        this.allowedTables = Arrays
                .stream(configuredTables.split(","))
                .map(String::strip)
                .filter(table -> !table.isEmpty())
                .collect(Collectors.toUnmodifiableSet());

        if (allowedTables.isEmpty()) {
            throw new IllegalArgumentException(
                    "No authorized AI tables configured"
            );
        }
    }

    public boolean isAllowed(String schemaName, String tableName) {
        return allowedTables.contains(schemaName + "." + tableName);
    }

    public Set<String> getAllowedTables() {
        return allowedTables;
    }

}
