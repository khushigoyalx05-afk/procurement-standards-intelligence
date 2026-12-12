package com.example.standards.service;

import com.example.standards.entity.Standard;
import com.example.standards.repository.StandardRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StandardVectorSyncService {

    private final StandardRepository standardRepository;
    private final VectorStore vectorStore;

    public StandardVectorSyncService(
            StandardRepository standardRepository,
            VectorStore vectorStore) {

        this.standardRepository = standardRepository;
        this.vectorStore = vectorStore;
    }

    public void syncAllStandards() {
        vectorStore.delete("sourceType == 'STANDARD'");

        List<Standard> standards = standardRepository.findAll();

        List<Document> documents = new ArrayList<>();

        for (Standard standard : standards) {
            String content = """
        IS Number: %s
        Title: %s
        Scope: %s
        Sector: %s
        Edition: %s
        Revision: %s
        Status: %s
        Source: %s
        Source URL: %s
        """.formatted(
                    standard.getIsNumber(),
                    standard.getTitle(),
                    standard.getScope(),
                    standard.getSector(),
                    standard.getEdition(),
                    standard.getRevision(),
                    standard.getStatus(),
                    standard.getSource(),
                    standard.getSourceUrl()
            );

            Document document = new Document(content);
            document.getMetadata().put("databaseId", standard.getId());
            document.getMetadata().put("isNumber", standard.getIsNumber());
            document.getMetadata().put("title", standard.getTitle());
            document.getMetadata().put("sector", standard.getSector());
            document.getMetadata().put("edition", standard.getEdition());
            document.getMetadata().put("status", standard.getStatus());
            if (standard.getSource() != null) {
                document.getMetadata().put("source", standard.getSource());
            }

            if (standard.getSourceUrl() != null) {
                document.getMetadata().put("sourceUrl", standard.getSourceUrl());
            }
            if (standard.getRevision() != null) {
                document.getMetadata().put("revision", standard.getRevision());
            }
            document.getMetadata().put("sourceType", "STANDARD");

            documents.add(document);
        }

        if (!documents.isEmpty()) {
            vectorStore.add(documents);
        }
    }
    public void syncStandard(Standard standard) {

        String content = """
            IS Number: %s
            Title: %s
            Scope: %s
            Sector: %s
            Edition: %s
            Revision: %s
            Status: %s
            Source: %s
            Source URL: %s
            """.formatted(
                standard.getIsNumber(),
                standard.getTitle(),
                standard.getScope(),
                standard.getSector(),
                standard.getEdition(),
                standard.getRevision(),
                standard.getStatus(),
                standard.getSource(),
                standard.getSourceUrl()
        );

        Document document = new Document(content);

        document.getMetadata().put(
                "databaseId",
                standard.getId()
        );

        document.getMetadata().put(
                "isNumber",
                standard.getIsNumber()
        );

        document.getMetadata().put(
                "title",
                standard.getTitle()
        );

        document.getMetadata().put(
                "sector",
                standard.getSector()
        );

        document.getMetadata().put(
                "edition",
                standard.getEdition()
        );

        document.getMetadata().put(
                "status",
                standard.getStatus()
        );

        if (standard.getSource() != null) {
            document.getMetadata().put(
                    "source",
                    standard.getSource()
            );
        }

        if (standard.getSourceUrl() != null) {
            document.getMetadata().put(
                    "sourceUrl",
                    standard.getSourceUrl()
            );
        }

        if (standard.getRevision() != null) {
            document.getMetadata().put(
                    "revision",
                    standard.getRevision()
            );
        }

        document.getMetadata().put(
                "sourceType",
                "STANDARD"
        );

        vectorStore.add(List.of(document));
    }
}