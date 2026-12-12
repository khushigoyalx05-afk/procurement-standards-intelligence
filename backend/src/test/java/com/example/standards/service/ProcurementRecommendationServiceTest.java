package com.example.standards.service;

import com.example.standards.dto.HybridSearchResult;
import com.example.standards.dto.RequirementExtractionResult;
import com.example.standards.dto.RequirementItem;
import com.example.standards.dto.RelevanceAnalysis;
import com.example.standards.dto.StandardRequirementEvidence;
import com.example.standards.entity.Standard;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProcurementRecommendationServiceTest {

    @Test
    void shouldBuildRecommendationEvidenceFromRequirementAndStandard() {

        RequirementExtractionService extractionService =
                mock(RequirementExtractionService.class);

        HybridSearchService hybridSearchService =
                mock(HybridSearchService.class);

        RagService ragService =
                mock(RagService.class);

        RecommendationDecisionService decisionService =
                new RecommendationDecisionService();

        Neo4jService neo4jService =
                mock(Neo4jService.class);

        CertificationRequirementService certificationService =
                mock(CertificationRequirementService.class);

        ProcurementRecommendationService service =
                new ProcurementRecommendationService(
                        extractionService,
                        hybridSearchService,
                        ragService,
                        decisionService,
                        neo4jService,
                        certificationService
                );

        // Procurement requirement
        RequirementItem item = mock(RequirementItem.class);

        when(item.getCategory())
                .thenReturn("PRODUCT");

        when(item.getRequirement())
                .thenReturn("LED street lighting luminaires");

        RequirementExtractionResult extractionResult =
                mock(RequirementExtractionResult.class);

        when(extractionResult.getRequirements())
                .thenReturn(List.of(item));

        when(extractionService.extractRequirements(
                "LED street lighting luminaires"))
                .thenReturn(extractionResult);

        // Standard candidate
        Standard standard = mock(Standard.class);

        when(standard.getIsNumber())
                .thenReturn("IS 16107 : Part 2 : Sec 2 (2017)");

        when(standard.getTitle())
                .thenReturn("LED Street Lighting Luminaire");

        when(standard.getStatus())
                .thenReturn("CURRENT");

        when(standard.getEdition())
                .thenReturn("2017");

        when(standard.getRevision())
                .thenReturn(null);

        when(standard.getHasAmendments())
                .thenReturn(false);

        when(standard.getLatestAmendment())
                .thenReturn(null);

        when(standard.getSource())
                .thenReturn("BIS");

        when(standard.getSourceUrl())
                .thenReturn("https://example.com");

        when(standard.getStatusEvidence())
                .thenReturn("BIS evidence");

        HybridSearchResult searchResult =
                mock(HybridSearchResult.class);

        when(searchResult.getStandard())
                .thenReturn(standard);

        when(searchResult.getHybridScore())
                .thenReturn(0.85);

        when(hybridSearchService.search(
                "LED street lighting luminaires"))
                .thenReturn(List.of(searchResult));

        // RAG evidence
        RelevanceAnalysis analysis =
                mock(RelevanceAnalysis.class);

        when(analysis.getType())
                .thenReturn("POTENTIALLY_RELEVANT");

        when(analysis.getReason())
                .thenReturn(
                        "The standard explicitly identifies LED street lighting luminaires."
                );

        when(analysis.getEvidenceLevel())
                .thenReturn("PRODUCT_APPLICATION_SPECIFIC");

        when(analysis.isEvidenceEstablished())
                .thenReturn(true);

        when(analysis.getEvidenceQuote())
                .thenReturn("LED Street Lighting Luminaire");

        when(ragService.analyzeRelevance(
                "LED street lighting luminaires",
                standard))
                .thenReturn(analysis);

        // No related standards / certification evidence
        when(neo4jService.getRelatedStandards(
                "IS 16107 : Part 2 : Sec 2 (2017)"))
                .thenReturn(List.of());

        when(certificationService.getByIsNumber(
                "IS 16107 : Part 2 : Sec 2 (2017)"))
                .thenReturn(List.of());

        // Execute
        List<StandardRequirementEvidence> results =
                service.recommend(
                        "LED street lighting luminaires"
                );

        // Verify
        assertNotNull(results);
        assertEquals(1, results.size());

        StandardRequirementEvidence evidence =
                results.get(0);

        assertEquals(
                "IS 16107 : Part 2 : Sec 2 (2017)",
                evidence.getIsNumber()
        );

        assertEquals(
                "LED Street Lighting Luminaire",
                evidence.getTitle()
        );

        assertEquals(
                1,
                evidence.getTotalRequirements()
        );

        assertEquals(
                1,
                evidence.getMatchedRequirementCount()
        );

        assertEquals(
                1.0,
                evidence.getCoverage(),
                0.0001
        );

        assertEquals(
                "POTENTIALLY_RELEVANT",
                evidence.getRelevanceType()
        );

        assertEquals(
                "PRODUCT_APPLICATION_SPECIFIC",
                evidence.getEvidenceLevel()
        );

        assertEquals(
                "POTENTIAL",
                evidence.getRecommendationStatus()
        );
    }
}