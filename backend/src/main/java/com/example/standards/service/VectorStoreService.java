package com.example.standards.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VectorStoreService {

    private final VectorStore vectorStore;

    public VectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void addStandard(String isNumber, String title, String scope, String sector) {

        String content = """
                IS Number: %s
                Title: %s
                Scope: %s
                Sector: %s
                """.formatted(isNumber, title, scope, sector);

        Document document = new Document(content);

        vectorStore.add(List.of(document));
    }

    public List<Document> search(String query) {

        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(5)
                .filterExpression("sourceType == 'STANDARD'")
                .build();

        return vectorStore.similaritySearch(searchRequest);
    }
}