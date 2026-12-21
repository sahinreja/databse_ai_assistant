
package com.databaseai.assistant.controller;

import com.databaseai.assistant.dto.schema.DatabaseSchemaResponse;
import com.databaseai.assistant.dto.schema.SchemaContextResponse;
import com.databaseai.assistant.service.DatabaseSchemaService;

import com.databaseai.assistant.service.SchemaContextService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/schema")
public class SchemaController {

    private final DatabaseSchemaService databaseSchemaService;
    private final SchemaContextService schemaContextService;

    public SchemaController(
            DatabaseSchemaService databaseSchemaService, SchemaContextService schemaContextService) {
        this.databaseSchemaService = databaseSchemaService;
        this.schemaContextService = schemaContextService;
    }

    @GetMapping
    public DatabaseSchemaResponse getSchema() {
        return databaseSchemaService.getDatabaseSchema();
    }

    @GetMapping("/context")
    public SchemaContextResponse getSchemaContext(){
        String context =
                schemaContextService.generateSchemaContext();

        int characterCount = context.length();

        int estimatedTokenCount =
                (int) Math.ceil(characterCount / 4.0);

        return new SchemaContextResponse(
                context,
                characterCount,
                estimatedTokenCount
        );
    }
}
