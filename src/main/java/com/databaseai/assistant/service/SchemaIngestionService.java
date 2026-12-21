package com.databaseai.assistant.service;

import com.databaseai.assistant.dto.schema.SchemaIngestionResponse;
import com.databaseai.assistant.repository.SchemaVectorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class SchemaIngestionService {
    private static final Logger log = LoggerFactory.getLogger(SchemaIngestionService.class);


    private final SchemaDocumentService schemaDocumentService;
    private final SchemaVectorRepository schemaVectorRepository;
    private final VectorStore vectorStore;

    public SchemaIngestionService(SchemaDocumentService schemaDocumentService,
                                  SchemaVectorRepository schemaVectorRepository,
                                  VectorStore vectorStore) {
        this.schemaDocumentService = schemaDocumentService;
        this.schemaVectorRepository = schemaVectorRepository;
        this.vectorStore = vectorStore;
    }

    public synchronized SchemaIngestionResponse ingestSchema(){
        long startTime = System.nanoTime();

        List<Document> documents = schemaDocumentService.generateDocuments();

        Map<String, SchemaVectorRepository.StoredDocument> existingDocuments =
                schemaVectorRepository.findStoreDocuments();

        List<Document> documentToStore = new ArrayList<>();


        int inserted = 0;
        int updated = 0;
        int skipped = 0;

        for(Document document : documents){
            SchemaVectorRepository.StoredDocument existing =
                    existingDocuments.get(document.getId());
            if(existing == null){
                documentToStore.add(document);
                inserted++;
                continue;
            }
            if(hasChanged(document, existing)){
                documentToStore.add(document);
                updated++;
            }else{
                skipped++;
            }

        }

        if(!documents.isEmpty()){
            vectorStore.add(documentToStore);
        }

        long durationMs = (System.nanoTime() - startTime) / 1_000_000;


        log.info(
                "Schema ingestion completed: total={}, "
                        + "inserted={}, updated={}, "
                        + "skipped={}, durationMs={}",
                documents.size(),
                inserted,
                updated,
                skipped,
                durationMs
        );


        return new SchemaIngestionResponse(
                documents.size(),
                inserted,
                updated,
                skipped,
                durationMs,
                Instant.now()
        );

    }

    private boolean hasChanged(
            Document document,
            SchemaVectorRepository.StoredDocument existing
    ) {

        Map<String, Object> metadata =
                document.getMetadata();

        String fingerprint =
                (String) metadata.get("fingerprint");

        String embeddingModel =
                (String) metadata.get("embeddingModel");

        int dimensions =
                ((Number) metadata.get(
                        "embeddingDimensions"
                )).intValue();

        return !Objects.equals(
                fingerprint,
                existing.fingerprint()
        )
                || !Objects.equals(
                embeddingModel,
                existing.embeddingModel()
        )
                || dimensions != existing.dimensions();
    }
}
