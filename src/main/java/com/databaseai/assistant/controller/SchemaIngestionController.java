package com.databaseai.assistant.controller;

import com.databaseai.assistant.dto.schema.SchemaIngestionResponse;
import com.databaseai.assistant.service.SchemaDocumentService;
import com.databaseai.assistant.service.SchemaIngestionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schema")
public class SchemaIngestionController {
    private final SchemaDocumentService schemaDocumentService;

    private final SchemaIngestionService schemaIngestionService;

    public SchemaIngestionController(
            SchemaDocumentService schemaDocumentService,
            SchemaIngestionService schemaIngestionService
    ) {

        this.schemaDocumentService = schemaDocumentService;
        this.schemaIngestionService = schemaIngestionService;
    }

    @GetMapping("/documents")
    public List<Map<String, Object>> getDocuments() {

        return schemaDocumentService.generateDocuments()
                .stream()
                .map(document ->
                        Map.<String, Object>of(
                                "id", document.getId(),
                                "content", document.getText(),
                                "metadata", document.getMetadata()
                        )
                )
                .toList();
    }

    @PostMapping("/ingest")
    public SchemaIngestionResponse ingestSchema() {

        return schemaIngestionService.ingestSchema();
    }
}
