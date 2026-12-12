package com.example.standards.service;

import com.example.standards.dto.StandardRequirementEvidence;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecommendationDecisionServiceTest {

    private final RecommendationDecisionService service =
            new RecommendationDecisionService();

    @Test
    void shouldRecommendWhenDirectlyRelevantAndCoverageExists() {

        StandardRequirementEvidence evidence =
                new StandardRequirementEvidence(
                        "IS 10322 (Part 5/Sec 3):2026",
                        "Luminaires for road and street lighting"
                );

        evidence.setRelevanceType("DIRECTLY_RELEVANT");
        evidence.setCoverage(1.0);

        String result =
                service.determineStatus(evidence);

        assertEquals("RECOMMENDED", result);
    }

    @Test
    void shouldMarkPotentialWhenPotentiallyRelevantAndCoverageExists() {

        StandardRequirementEvidence evidence =
                new StandardRequirementEvidence(
                        "IS 16107 : Part 2 : Sec 2 (2017)",
                        "LED Street Lighting Luminaire"
                );

        evidence.setRelevanceType("POTENTIALLY_RELEVANT");
        evidence.setCoverage(1.0);

        String result =
                service.determineStatus(evidence);

        assertEquals("POTENTIAL", result);
    }

    @Test
    void shouldReturnInsufficientEvidenceWhenCoverageIsZero() {

        StandardRequirementEvidence evidence =
                new StandardRequirementEvidence(
                        "IS 10322 (Part 5/Sec 1):2026",
                        "Fixed general purpose luminaires"
                );

        evidence.setRelevanceType("POTENTIALLY_RELEVANT");
        evidence.setCoverage(0.0);

        String result =
                service.determineStatus(evidence);

        assertEquals("INSUFFICIENT_EVIDENCE", result);
    }

    @Test
    void shouldReturnInsufficientEvidenceForUnknownRelevance() {

        StandardRequirementEvidence evidence =
                new StandardRequirementEvidence(
                        "IS TEST",
                        "Test Standard"
                );

        evidence.setRelevanceType("INSUFFICIENT_EVIDENCE");
        evidence.setCoverage(1.0);

        String result =
                service.determineStatus(evidence);

        assertEquals("INSUFFICIENT_EVIDENCE", result);
    }

    @Test
    void shouldReturnInsufficientEvidenceForNullEvidence() {

        String result =
                service.determineStatus(null);

        assertEquals("INSUFFICIENT_EVIDENCE", result);
    }
}