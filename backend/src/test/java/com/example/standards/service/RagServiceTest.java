package com.example.standards.service;

import com.example.standards.dto.RelevanceAnalysis;
import com.example.standards.entity.Standard;
import com.example.standards.repository.CertificationRequirementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class RagServiceTest {

    @Test
    void shouldAcceptVerifiableProductSpecificEvidence() {

        ChatClient.Builder chatClientBuilder =
                mock(ChatClient.Builder.class);

        ChatClient chatClient =
                mock(ChatClient.class, RETURNS_DEEP_STUBS);

        when(chatClientBuilder.build())
                .thenReturn(chatClient);

        when(chatClient.prompt()
                .user(anyString())
                .call()
                .content())
                .thenReturn("""
                        {
                          "type": "POTENTIALLY_RELEVANT",
                          "reason": "The standard explicitly identifies the same product.",
                          "matchedEvidence": [
                            "LED Street Lighting Luminaire"
                          ],
                          "missingEvidence": [],
                          "evidenceLevel": "PRODUCT_APPLICATION_SPECIFIC",
                          "evidenceEstablished": true,
                          "evidenceQuote": "LED Street Lighting Luminaire"
                        }
                        """);

        HybridSearchService hybridSearchService =
                mock(HybridSearchService.class);

        Neo4jService neo4jService =
                mock(Neo4jService.class);

        CertificationRequirementRepository
                certificationRequirementRepository =
                mock(CertificationRequirementRepository.class);

        VersionComparisonService versionComparisonService =
                mock(VersionComparisonService.class);

        RagService ragService =
                new RagService(
                        hybridSearchService,
                        chatClientBuilder,
                        neo4jService,
                        certificationRequirementRepository,
                        versionComparisonService
                );

        Standard standard = mock(Standard.class);

        when(standard.getTitle())
                .thenReturn(
                        "Luminaires Performance Part 2 Particular Requirements Section 2 LED Street Lighting Luminaire"
                );

        when(standard.getScope())
                .thenReturn(
                        "Performance requirements for LED street lighting luminaires."
                );

        when(standard.getIsNumber())
                .thenReturn(
                        "IS 16107 : Part 2 : Sec 2 (2017)"
                );

        RelevanceAnalysis result =
                ragService.analyzeRelevance(
                        "LED street lighting luminaires",
                        standard
                );

        assertNotNull(result);

        assertEquals(
                "POTENTIALLY_RELEVANT",
                result.getType()
        );

        assertEquals(
                "PRODUCT_APPLICATION_SPECIFIC",
                result.getEvidenceLevel()
        );

        assertTrue(
                result.isEvidenceEstablished()
        );

        assertEquals(
                "LED Street Lighting Luminaire",
                result.getEvidenceQuote()
        );

        assertFalse(
                result.getMatchedEvidence().isEmpty()
        );
    }
}