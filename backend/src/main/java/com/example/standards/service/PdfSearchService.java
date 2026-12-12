
package com.example.standards.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PdfSearchService {

    private final VectorStore vectorStore;

    public PdfSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> search(String query) {

        SearchRequest searchRequest =
                SearchRequest.builder()
                        .query(query)
                        .topK(5)
                        .filterExpression("sourceType == 'PROCUREMENT_DOCUMENT'")
                        .build();

        return vectorStore.similaritySearch(searchRequest);
    }

    public String getDocumentText(String query) {

        List<Document> documents = search(query);

        return documents.stream()
                .map(Document::getText)
                .filter(text -> text != null && !text.isBlank())
                .reduce("", (a, b) -> a + "\n\n" + b);
    }
}