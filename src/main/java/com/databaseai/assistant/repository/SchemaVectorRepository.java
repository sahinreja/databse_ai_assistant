package com.databaseai.assistant.repository;

import org.apache.catalina.Store;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class SchemaVectorRepository {

    private final JdbcTemplate jdbcTemplate;

    public SchemaVectorRepository(
            @Qualifier("vectorJdbcTemplate")
            JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, StoredDocument> findStoreDocuments() {
        String sql = """
                SELECT
                    id::text AS document_id,
                    metadata ->> 'fingerprint' as fingerprint,
                    metadata ->> 'embeddingModel' as embedding_model,
                    vector_dims(embedding) as dimensions
                FROM ai_schema.schema_vector_store
                WHERE metadata ->> 'documentType' = 'DATABASE_SCHEMA'
                    AND metadata ->> 'databaseName' = current_database()
                """;

        return jdbcTemplate.query(
                sql,
                resultSet -> {
                    Map<String, StoredDocument> documents = new HashMap<>();
                    while (resultSet.next()) {
                        String id = resultSet.getString("document_id");
                        StoredDocument storedDocument = new StoredDocument(
                                resultSet.getString("fingerprint"),
                                resultSet.getString("embedding_model"),
                                resultSet.getInt("dimensions")
                        );

                        documents.put(id, storedDocument);

                    }
                    return documents;
                }
        );
    }

    public record StoredDocument(
            String fingerprint,
            String embeddingModel,
            int dimensions

    ) {

    }

}
