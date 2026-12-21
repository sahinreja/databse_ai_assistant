package com.databaseai.assistant.service;

import com.databaseai.assistant.dto.schema.DatabaseSchemaResponse;
import com.databaseai.assistant.dto.schema.TableSchema;
import com.databaseai.assistant.security.TableAccessPolicy;
import com.databaseai.assistant.util.DocumentUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SchemaDocumentService {
    private final DatabaseSchemaService databaseSchemaService;
    private final TableAccessPolicy tableAccessPolicy;
    private final SchemaContextService schemaContextService;
    private final String embeddingModel;
    private final int dimensions;

    public SchemaDocumentService(DatabaseSchemaService databaseSchemaService,
                                 TableAccessPolicy tableAccessPolicy,
                                 SchemaContextService schemaContextService,
                                 @Value("${spring.ai.openai.embedding.options.model}")
                                 String embeddingModel,
                                 @Value("${app.vector.dimensions}")
                                 int dimensions) {
        this.databaseSchemaService = databaseSchemaService;
        this.tableAccessPolicy = tableAccessPolicy;
        this.schemaContextService = schemaContextService;
        this.embeddingModel = embeddingModel;
        this.dimensions = dimensions;
    }

    public List<Document> generateDocuments() {
        DatabaseSchemaResponse dbSchema =
                databaseSchemaService.getDatabaseSchema();
        return dbSchema.tables().stream()
                .filter(
                        tbSchema -> tableAccessPolicy.isAllowed(
                                tbSchema.schemaName(),
                                tbSchema.tableName()
                        )
                ).sorted(
                        Comparator.comparing(TableSchema::schemaName)
                                .thenComparing(TableSchema::tableName)
                ).map(
                        tbSchema -> createDocument(dbSchema.databaseName(), tbSchema)
                ).toList();
    }

    private Document createDocument(
            String databaseName,
            TableSchema tableSchema
    ) {
        String content = schemaContextService.generateTableContext(tableSchema);
        String documentId = DocumentUtils.generateDocumentId(
                databaseName,
                tableSchema.schemaName(),
                tableSchema.tableName()
        );
        String fingerPrint = DocumentUtils.generateFingerPrint(content);
        Map<String, Object> metadata = createMetadata(databaseName, tableSchema, fingerPrint);
        return new Document(
                documentId,
                content,
                metadata
        );
    }

    private @NonNull Map<String, Object> createMetadata(
            String databaseName,
            TableSchema tableSchema,
            String fingerPrint) {

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("databaseName", databaseName);
        metadata.put("schemaName", tableSchema.schemaName());
        metadata.put("tableName", tableSchema.tableName());

        metadata.put("qualifiedTableName", tableSchema.schemaName() + "." + tableSchema.tableName());

        metadata.put("documentType", "DATABASE_SCHEMA");
        metadata.put("columnCount", tableSchema.columns().size());

        metadata.put("fingerprint", fingerPrint);
        metadata.put("embeddingModel", embeddingModel);
        metadata.put("embeddingDimensions", dimensions);
        return metadata;
    }
}
