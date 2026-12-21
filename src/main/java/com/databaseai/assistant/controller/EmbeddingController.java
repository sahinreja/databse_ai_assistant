package com.databaseai.assistant.controller;

import com.databaseai.assistant.dto.embedding.EmbeddingRequest;
import com.databaseai.assistant.dto.embedding.EmbeddingResponse;
import com.databaseai.assistant.dto.embedding.VectorSearchResponse;

import com.databaseai.assistant.service.EmbeddingService;
import com.databaseai.assistant.service.VectorSearchService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/embeddings")
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    private final VectorSearchService vectorSearchService;

    public EmbeddingController(
            EmbeddingService embeddingService,
            VectorSearchService vectorSearchService
    ) {

        this.embeddingService = embeddingService;
        this.vectorSearchService = vectorSearchService;
    }

    @PostMapping("/generate")
    public EmbeddingResponse generate(
            @Valid @RequestBody EmbeddingRequest request
    ) {

        return embeddingService.generateEmbedding(
                request.text()
        );
    }

    @PostMapping("/samples")
    public Map<String, Object> storeSamples() {

        int count =
                vectorSearchService.storeSampleDocuments();

        return Map.of(
                "message", "Sample documents stored",
                "documentCount", count
        );
    }

    @PostMapping("/search")
    public List<VectorSearchResponse> search(
            @Valid @RequestBody EmbeddingRequest request
    ) {

        return vectorSearchService.search(
                request.text()
        );
    }

    @DeleteMapping("/samples")
    public Map<String, String> deleteSamples() {

        vectorSearchService.deleteSampleDocuments();

        return Map.of(
                "message", "Sample documents deleted"
        );
    }
}