package com.example.standards.service;

import com.example.standards.dto.HybridSearchResult;
import com.example.standards.dto.Recommendation;
import com.example.standards.dto.RequirementExtractionResult;
import com.example.standards.dto.RequirementItem;
import com.example.standards.dto.RequirementMatch;
import com.example.standards.dto.RelevanceAnalysis;
import com.example.standards.dto.StandardRequirementEvidence;
import com.example.standards.dto.VersionEvidence;
import com.example.standards.entity.CertificationRequirement;
import com.example.standards.entity.Standard;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProcurementRecommendationService {

    private final RequirementExtractionService requirementExtractionService;
    private final HybridSearchService hybridSearchService;
    private final RagService ragService;
    private final RecommendationDecisionService recommendationDecisionService;
    private final Neo4jService neo4jService;
    private final CertificationRequirementService certificationRequirementService;

    public ProcurementRecommendationService(
            RequirementExtractionService requirementExtractionService,
            HybridSearchService hybridSearchService,
            RagService ragService,
            RecommendationDecisionService recommendationDecisionService,
            Neo4jService neo4jService,
            CertificationRequirementService certificationRequirementService) {

        this.requirementExtractionService =
                requirementExtractionService;

        this.hybridSearchService =
                hybridSearchService;

        this.ragService =
                ragService;

        this.recommendationDecisionService =
                recommendationDecisionService;

        this.neo4jService =
                neo4jService;

        this.certificationRequirementService =
                certificationRequirementService;
    }

    public List<StandardRequirementEvidence> recommend(
            String documentText) {

        /*
         * STEP 1
         * Extract explicit procurement requirements.
         */
        RequirementExtractionResult extractionResult =
                requirementExtractionService
                        .extractRequirements(documentText);

        /*
         * Stores evidence grouped by IS number.
         */
        Map<String, StandardRequirementEvidence> evidenceMap =
                new LinkedHashMap<>();

        /*
         * Prevents the same requirement from being added
         * multiple times to the same standard.
         */
        Map<String, Set<String>> processedRequirements =
                new HashMap<>();

        /*
         * STEP 2
         * Search standards for every extracted requirement.
         */
        for (RequirementItem item :
                extractionResult.getRequirements()) {

            List<HybridSearchResult> results =
                    hybridSearchService.search(
                            item.getRequirement()
                    );

            for (HybridSearchResult result :
                    results) {

                Standard standard =
                        result.getStandard();

                /*
                 * Create a stable key for the requirement.
                 */
                String requirementKey =
                        item.getCategory()
                                + "|"
                                + item.getRequirement()
                                .trim()
                                .toLowerCase();

                Set<String> processedForStandard =
                        processedRequirements.computeIfAbsent(
                                standard.getIsNumber(),
                                key -> new HashSet<>()
                        );

                /*
                 * Avoid duplicate requirement matches
                 * for the same standard.
                 */
                if (processedForStandard.contains(
                        requirementKey)) {

                    continue;
                }

                processedForStandard.add(
                        requirementKey
                );

                /*
                 * Create evidence object for the standard
                 * if it does not already exist.
                 */
                StandardRequirementEvidence evidence =
                        evidenceMap.computeIfAbsent(
                                standard.getIsNumber(),
                                key -> new StandardRequirementEvidence(
                                        standard.getIsNumber(),
                                        standard.getTitle()
                                )
                        );

                /*
                 * STEP 3
                 * Ask RAG to classify the relationship between
                 * the procurement requirement and the standard.
                 */
                RelevanceAnalysis analysis =
                        ragService.analyzeRelevance(
                                item.getRequirement(),
                                standard
                        );

                /*
                 * Create requirement-level evidence.
                 */
                RequirementMatch match =
                        new RequirementMatch(
                                item.getCategory(),
                                item.getRequirement(),
                                result.getHybridScore()
                        );

                match.setRelevanceType(
                        analysis.getType()
                );

                match.setRelevanceReason(
                        analysis.getReason()
                );

                /*
                 * NEW:
                 * Preserve the evidence classification returned
                 * by the RAG layer.
                 */
                match.setEvidenceLevel(
                        analysis.getEvidenceLevel()
                );
                match.setEvidenceEstablished(
                        analysis.isEvidenceEstablished()
                );

                match.setEvidenceQuote(
                        analysis.getEvidenceQuote()
                );

                evidence.addMatch(
                        match
                );

                /*
                 * Store version evidence once per standard.
                 */
                if (evidence.getVersionEvidence() == null) {

                    VersionEvidence versionEvidence =
                            new VersionEvidence(
                                    standard.getStatus(),
                                    standard.getEdition(),
                                    standard.getRevision(),
                                    standard.getHasAmendments(),
                                    standard.getLatestAmendment(),
                                    standard.getSource(),
                                    standard.getSourceUrl()
                            );

                    versionEvidence.setStatusEvidence(
                            standard.getStatusEvidence()
                    );

                    evidence.setVersionEvidence(
                            versionEvidence
                    );
                }
            }
        }

        /*
         * STEP 4
         * Set total number of extracted requirements.
         */
        int totalRequirements =
                extractionResult
                        .getRequirements()
                        .size();

        for (StandardRequirementEvidence evidence :
                evidenceMap.values()) {

            evidence.setTotalRequirements(
                    totalRequirements
            );
        }

        /*
         * STEP 5
         * Aggregate requirement-level relevance evidence
         * into standard-level evidence.
         */
        /*
         * STEP 5
         * Aggregate requirement-level relevance evidence
         * into standard-level evidence.
         */
        for (StandardRequirementEvidence evidence :
                evidenceMap.values()) {

            int relevantRequirementCount = 0;

            /*
             * Count requirements that have established evidence.
             */
            for (RequirementMatch match :
                    evidence.getMatchedRequirements()) {

                if (match.isEvidenceEstablished()) {
                    relevantRequirementCount++;
                }
            }

            /*
             * Calculate requirement coverage.
             */
            double coverage = 0.0;

            if (totalRequirements > 0) {

                coverage =
                        (double)
                                relevantRequirementCount
                                / totalRequirements;
            }

            evidence.setCoverage(
                    coverage
            );

            /*
             * Default aggregate relevance.
             */
            String aggregatedRelevanceType =
                    "INSUFFICIENT_EVIDENCE";

            String aggregatedRelevanceReason =
                    "The provided evidence could not establish "
                            + "a reliable relevance classification.";

            /*
             * Track the strongest type of evidence found.
             */
            boolean hasDirect = false;
            boolean hasPotential = false;
            boolean hasInsufficientEvidence = false;

            String directReason = null;
            String potentialReason = null;

            /*
             * Aggregate evidence level.
             */
            String aggregatedEvidenceLevel =
                    "INSUFFICIENT";

            /*
             * Examine all requirement-level matches.
             */
            for (RequirementMatch match :
                    evidence.getMatchedRequirements()) {

                /*
                 * DIRECT relevance.
                 *
                 * PRODUCT_APPLICATION_SPECIFIC is considered
                 * direct only when evidence was actually established.
                 */
                if ("PRODUCT_APPLICATION_SPECIFIC".equals(
                        match.getRelevanceType())
                        && match.isEvidenceEstablished()) {

                    hasDirect = true;

                    if (directReason == null) {

                        directReason =
                                match.getRelevanceReason();
                    }

                    /*
                     * Preserve the evidence level supplied by RAG.
                     */
                    if (match.getEvidenceLevel() != null
                            && !match.getEvidenceLevel().isBlank()
                            && !"INSUFFICIENT".equalsIgnoreCase(
                            match.getEvidenceLevel())) {

                        aggregatedEvidenceLevel =
                                match.getEvidenceLevel();
                    }
                }

                /*
                 * POTENTIAL relevance.
                 */
                if ("INDIRECT_RELATIONSHIP".equals(
                        match.getRelevanceType())) {

                    hasPotential = true;

                    if (potentialReason == null) {

                        potentialReason =
                                match.getRelevanceReason();
                    }

                    /*
                     * Only use potential evidence level when
                     * direct evidence has not already been found.
                     */
                    if (!hasDirect
                            && match.getEvidenceLevel() != null
                            && !match.getEvidenceLevel().isBlank()
                            && !"INSUFFICIENT".equalsIgnoreCase(
                            match.getEvidenceLevel())) {

                        aggregatedEvidenceLevel =
                                match.getEvidenceLevel();
                    }
                }

                /*
                 * INSUFFICIENT evidence.
                 *
                 * This is tracked for information, but it does NOT
                 * automatically override direct or potential evidence.
                 */
                if ("INSUFFICIENT_EVIDENCE".equals(
                        match.getRelevanceType())
                        || !match.isEvidenceEstablished()) {

                    hasInsufficientEvidence = true;
                }
            }

            /*
             * IMPORTANT:
             *
             * Priority:
             *
             * 1. DIRECT
             * 2. POTENTIAL
             * 3. INSUFFICIENT
             *
             * This prevents one unsupported requirement from
             * hiding a valid direct/potential relationship.
             */
            if (hasDirect) {

                aggregatedRelevanceType =
                        "PRODUCT_APPLICATION_SPECIFIC";

                aggregatedRelevanceReason =
                        directReason != null
                                ? directReason
                                : "The Standard directly establishes "
                                  + "the product application for one or more "
                                  + "procurement requirements.";

                /*
                 * If RAG did not provide a useful evidence level,
                 * use DIRECT for the aggregate.
                 */
                if (aggregatedEvidenceLevel == null
                        || aggregatedEvidenceLevel.isBlank()
                        || "INSUFFICIENT".equalsIgnoreCase(
                        aggregatedEvidenceLevel)) {

                    aggregatedEvidenceLevel =
                            "DIRECT";
                }

            } else if (hasPotential) {

                aggregatedRelevanceType =
                        "POTENTIALLY_RELEVANT";

                aggregatedRelevanceReason =
                        potentialReason != null
                                ? potentialReason
                                : "The Standard has an indirect relationship "
                                  + "with one or more procurement requirements.";

                /*
                 * If RAG did not provide a useful evidence level,
                 * use POTENTIAL for the aggregate.
                 */
                if (aggregatedEvidenceLevel == null
                        || aggregatedEvidenceLevel.isBlank()
                        || "INSUFFICIENT".equalsIgnoreCase(
                        aggregatedEvidenceLevel)) {

                    aggregatedEvidenceLevel =
                            "POTENTIAL";
                }

            } else {

                aggregatedRelevanceType =
                        "INSUFFICIENT_EVIDENCE";

                aggregatedRelevanceReason =
                        "The Standard does not provide sufficient explicit "
                                + "evidence for the procurement requirements.";

                aggregatedEvidenceLevel =
                        "INSUFFICIENT";
            }

            /*
             * Store aggregate relevance information.
             */
            evidence.setRelevanceType(
                    aggregatedRelevanceType
            );

            evidence.setRelevanceReason(
                    aggregatedRelevanceReason
            );

            /*
             * Store aggregate evidence level.
             */
            evidence.setEvidenceLevel(
                    aggregatedEvidenceLevel
            );
        }

        /*
         * STEP 6
         * Determine recommendation status.
         *
         * We deliberately keep this separate from
         * evidence-level classification for now.
         */
        for (StandardRequirementEvidence evidence :
                evidenceMap.values()) {

            String status =
                    recommendationDecisionService
                            .determineStatus(
                                    evidence
                            );

            evidence.setRecommendationStatus(
                    status
            );
        }

        /*
         * STEP 7
         * Add verified Neo4j relationships and
         * certification evidence.
         */
        for (StandardRequirementEvidence evidence :
                evidenceMap.values()) {

            /*
             * Related standards.
             */
            Collection<Map<String, Object>>
                    relatedStandards =
                    neo4jService.getRelatedStandards(
                            evidence.getIsNumber()
                    );

            evidence.setRelatedStandards(
                    relatedStandards
            );

            /*
             * Certification evidence.
             */
            List<CertificationRequirement>
                    certificationRequirements =
                    certificationRequirementService
                            .getByIsNumber(
                                    evidence.getIsNumber()
                            );

            List<Map<String, Object>>
                    certificationEvidence =
                    new ArrayList<>();

            for (CertificationRequirement requirement :
                    certificationRequirements) {

                Map<String, Object> certification =
                        new LinkedHashMap<>();

                certification.put(
                        "certificationType",
                        requirement.getCertificationType()
                );

                certification.put(
                        "requirementStatus",
                        requirement.getRequirementStatus()
                );

                certification.put(
                        "requirementDescription",
                        requirement.getRequirementDescription()
                );

                certification.put(
                        "source",
                        requirement.getSource()
                );

                certification.put(
                        "sourceUrl",
                        requirement.getSourceUrl()
                );

                certificationEvidence.add(
                        certification
                );
            }

            evidence.setCertificationRequirements(
                    certificationEvidence
            );
        }

        /*
         * STEP 8
         * Return all standard evidence.
         */
        return new ArrayList<>(
                evidenceMap.values()
        );
    }
}