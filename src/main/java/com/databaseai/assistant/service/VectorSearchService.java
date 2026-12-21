package com.databaseai.assistant.service;

import com.databaseai.assistant.dto.embedding.VectorSearchResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class VectorSearchService {
    private final VectorStore vectorStore;

    public VectorSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int storeSampleDocuments(){
        List<Document> documents = List.of(

                createDocument(
                        "employees",
                        """
                        The employees table contains employee names,
                        salaries, ages, designations, departments
                        and joining dates.
                        """
                ),

                createDocument(
                        "departments",
                        """
                        The departments table contains department
                        names and their office locations.
                        """
                ),

                createDocument(
                        "projects",
                        """
                        The projects table contains project names,
                        project budgets and assigned employee IDs.
                        """
                )
        );

        vectorStore.add(documents);

        return documents.size();
    }

    private Document createDocument(String tableName, String content){
        String id = UUID.nameUUIDFromBytes(("sample:" + tableName).getBytes(StandardCharsets.UTF_8))
                .toString();

        return new Document(
                id,
                content.strip(),
                Map.of(
                        "tableName", tableName,
                        "documentType", "SAMPLE_SCHEMA"
                )
        );
    }

    public List<VectorSearchResponse> search(String question){
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.0)
                .filterExpression(
                        "documentType == 'SAMPLE_SCHEMA'"
                )
                .build();

        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        return documents.stream().map(
                document -> new VectorSearchResponse(
                        document.getId(),
                        document.getText(),
                        document.getScore(),
                        document.getMetadata()
                )
        ).toList();
    }

    public void deleteSampleDocuments(){
        List<String> ids  = Stream.of(
                "employees",
                "departments",
                "projects")
                .map(
                        table ->
                                UUID.nameUUIDFromBytes(
                                        ("sample:" +table).getBytes(StandardCharsets.UTF_8)
                                ).toString()
                )
                .toList();

        vectorStore.delete(ids);
    }
}
