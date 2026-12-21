package com.databaseai.assistant.config;


import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType.COSINE_DISTANCE;

@Configuration
public class VectorStoreConfiguration {

    @Bean
    public VectorStore vectorStore(
            @Qualifier("vectorJdbcTemplate")
            JdbcTemplate jdbcTemplate,

            EmbeddingModel embeddingModel,

            @Value("${app.vector.schema-name}")
            String schemaName,

            @Value("${app.vector.table-name}")
            String tableName,

            @Value("${app.vector.dimensions}")
            int dimensions
    ){
        return PgVectorStore.builder(
                        jdbcTemplate,
                        embeddingModel)
                .schemaName(schemaName)
                .vectorTableName(tableName)
                .dimensions(dimensions)
                .distanceType(COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(false)
                .build();
    }
}


