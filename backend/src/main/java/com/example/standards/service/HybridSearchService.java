package com.example.standards.service;

import com.example.standards.dto.HybridSearchResult;
import com.example.standards.entity.Standard;
import com.example.standards.repository.StandardRepository;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import com.example.standards.service.LanguageProcessingService;

import java.util.*;

@Service
public class HybridSearchService {

    private final StandardRepository standardRepository;
    private final VectorStoreService vectorStoreService;
    private final LanguageProcessingService languageProcessingService;

    public HybridSearchService(
            StandardRepository standardRepository,
            VectorStoreService vectorStoreService,
            LanguageProcessingService languageProcessingService) {

        this.standardRepository = standardRepository;
        this.vectorStoreService = vectorStoreService;
        this.languageProcessingService = languageProcessingService;
    }

    public List<HybridSearchResult> search(String query) {

        String normalizedQuery =
                languageProcessingService
                        .normalizeQuery(query);

        query = normalizedQuery;
        // 1. Keyword search
        List<Standard> keywordResults =
                standardRepository.searchStandards(query);

        // 2. Semantic/vector search
        List<Document> vectorResults =
                vectorStoreService.search(query);
        System.out.println("========== VECTOR DEBUG ==========");
        System.out.println("VECTOR RESULTS COUNT: " + vectorResults.size());
        System.out.println("==================================");

        // Store keyword scores
        Map<Long, Double> keywordScores = new HashMap<>();

        String lowerQuery = query.toLowerCase();

        for (Standard standard : keywordResults) {

            double keywordScore = 0.0;

            // Title match = strongest
            if (standard.getTitle() != null &&
                    standard.getTitle()
                            .toLowerCase()
                            .contains(lowerQuery)) {

                keywordScore += 0.7;
            }

            // Scope match
            if (standard.getScope() != null &&
                    standard.getScope()
                            .toLowerCase()
                            .contains(lowerQuery)) {

                keywordScore += 0.2;
            }

            // Sector match
            if (standard.getSector() != null &&
                    standard.getSector()
                            .toLowerCase()
                            .contains(lowerQuery)) {

                keywordScore += 0.1;
            }

            keywordScores.put(
                    standard.getId(),
                    Math.min(keywordScore, 1.0)
            );
        }

        // 3. Combine keyword + semantic scores
        Map<Long, Double> hybridScores = new HashMap<>();

        // Keyword contribution = 40%
        for (Map.Entry<Long, Double> entry :
                keywordScores.entrySet()) {

            hybridScores.put(
                    entry.getKey(),
                    entry.getValue() * 0.4
            );
        }

        // Semantic contribution = 60%
        for (Document document : vectorResults) {

            System.out.println("VECTOR RESULT:");
            System.out.println(document.getMetadata());
            System.out.println(document.getText());

            Object databaseId = document.getMetadata().get("databaseId");
            Object distance = document.getMetadata().get("distance");

            if (databaseId == null || !(distance instanceof Number)) {
                continue;
            }

            Long id = Long.valueOf(databaseId.toString());

            double semanticScore =
                    1.0 - ((Number) distance).doubleValue();

            semanticScore =
                    Math.max(0.0, Math.min(1.0, semanticScore));

            double weightedSemanticScore =
                    semanticScore * 0.6;

            hybridScores.merge(
                    id,
                    weightedSemanticScore,
                    Math::max
            );
        }

        // 4. Convert to result objects
        List<HybridSearchResult> results =
                new ArrayList<>();

        for (Long id : hybridScores.keySet()) {

            standardRepository.findById(id)
                    .ifPresent(standard ->
                            results.add(
                                    new HybridSearchResult(
                                            standard,
                                            hybridScores.get(id)
                                    )
                            )
                    );
        }

        // 5. Highest hybrid score first
        results.sort(
                Comparator.comparingDouble(
                        (HybridSearchResult result) ->
                                result.getHybridScore()
                ).reversed()
        );

// 6. Return only the top 3 candidates
        return results.stream()
                .limit(3)
                .toList();
    }
}