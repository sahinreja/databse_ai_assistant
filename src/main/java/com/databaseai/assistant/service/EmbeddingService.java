package com.databaseai.assistant.service;

import com.databaseai.assistant.dto.embedding.EmbeddingResponse;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {
    private final EmbeddingModel embeddingModel;
    private final String modelName;
    private final int expectedDimensions;

    public EmbeddingService(EmbeddingModel embeddingModel,
                            @Value("${spring.ai.openai.embedding.options.model}")
                            String modelName,
                            @Value("${app.vector.dimensions}")
                            int expectedDimensions) {
        this.embeddingModel = embeddingModel;
        this.modelName = modelName;
        this.expectedDimensions = expectedDimensions;
    }

    public EmbeddingResponse generateEmbedding(
            String text
    ){
        if(text==null || text.isBlank()){
            throw new IllegalArgumentException("Text cannot be empty");
        }

        float[] embedding = embeddingModel.embed(text);

        if(embedding.length != expectedDimensions){
            throw new IllegalStateException(
                    "Embedding dimension mismatch. Expected: "
                    + expectedDimensions
                    + ", Actual: "
                    + embedding.length
            );
        }

        return new EmbeddingResponse(
                text,
                modelName,
                embedding.length,
                embedding
        );
    }




}
