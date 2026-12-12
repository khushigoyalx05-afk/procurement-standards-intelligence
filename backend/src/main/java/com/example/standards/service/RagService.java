package com.example.standards.service;

import com.example.standards.dto.HybridSearchResult;
import com.example.standards.dto.Recommendation;
import com.example.standards.dto.RelevanceAnalysis;
import com.example.standards.dto.VersionEvidence;
import com.example.standards.entity.Standard;
import com.example.standards.repository.CertificationRequirementRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final HybridSearchService hybridSearchService;
    private final ChatClient chatClient;
    private final Neo4jService neo4jService;
    private final CertificationRequirementRepository certificationRequirementRepository;
    private final VersionComparisonService versionComparisonService;

    private String normalizeEvidenceText(String text) {
        if (text == null) {
            return "";
        }


        return text
                .toLowerCase()
                .replaceAll("\\s+", " ")
                .trim()
                .replaceAll("\\b(luminaires)\\b", "luminaire");
    }


    public RagService(
            HybridSearchService hybridSearchService,
            ChatClient.Builder chatClientBuilder,
            Neo4jService neo4jService,
            CertificationRequirementRepository certificationRequirementRepository,
            VersionComparisonService versionComparisonService) {

        this.hybridSearchService = hybridSearchService;
        this.chatClient = chatClientBuilder.build();
        this.neo4jService = neo4jService;
        this.certificationRequirementRepository =
                certificationRequirementRepository;
        this.versionComparisonService = versionComparisonService;
    }

    public RelevanceAnalysis analyzeRelevance(
            String query,
            Standard standard) {

        String requirement =
                query == null ? "" : query.trim();

        String title =
                standard.getTitle() == null
                        ? ""
                        : standard.getTitle().trim();

        String scope =
                standard.getScope() == null
                        ? ""
                        : standard.getScope().trim();

        /*
         * =========================================================
         * EVIDENCE-BASED RAG CLASSIFICATION
         * =========================================================
         *
         * The model may use only:
         *
         * 1. Procurement requirement
         * 2. Standard title
         * 3. Standard scope
         *
         * No domain-specific keyword rules are used.
         */

        String prompt = """
                You are an evidence-based classifier for an Indian Standards recommendation system.
                
                Your task is to determine whether the supplied Standard Title and Standard Scope establish an explicit, meaningful relationship with the procurement requirement.
                
                ==================================================
                1. ALLOWED INFORMATION
                ==================================================
                
                Use ONLY these inputs:
                
                1. Procurement requirement
                2. Standard number
                3. Standard Title
                4. Standard Scope
                
                Do NOT use:
                - outside knowledge
                - general industry knowledge
                - typical usage
                - common usage
                - assumptions
                - semantic similarity alone
                - inferred compatibility
                - inferred environment
                - inferred application
                - inferred performance
                - inferred safety
                - inferred regulatory applicability
                
                The Standard Title and Standard Scope are the ONLY evidence.
                
                ==================================================
                2. CLASSIFICATION TYPES
                ==================================================
                
                Return exactly ONE of these types:
                
                PRODUCT_APPLICATION_SPECIFIC
                INDIRECT_RELATIONSHIP
                INSUFFICIENT_EVIDENCE
                
                --------------------------------------------------
                PRODUCT_APPLICATION_SPECIFIC
                --------------------------------------------------
                
                Use PRODUCT_APPLICATION_SPECIFIC when the Standard Title or Scope explicitly establishes the same core product, application, use case, or characteristic required by the procurement requirement.
                
                Example:
                
                Procurement requirement:
                "suitable for road and street lighting applications"
                
                Standard evidence:
                "Luminaires for road and street lighting"
                
                The evidence explicitly establishes the required application.
                
                Therefore:
                
                type = PRODUCT_APPLICATION_SPECIFIC
                evidenceEstablished = true
                evidenceLevel = DIRECT
                
                --------------------------------------------------
                INDIRECT_RELATIONSHIP
                --------------------------------------------------
                
                Use INDIRECT_RELATIONSHIP only when:
                
                1. There is an explicit core relationship between the procurement requirement and the Standard Title/Scope,
                AND
                2. A NON-INDEPENDENT qualifier is missing.
                
                The underlying relationship must still be explicitly supported.
                
                Do NOT use INDIRECT_RELATIONSHIP for:
                - broad domain similarity
                - semantic similarity
                - typical usage
                - common usage
                - assumed compatibility
                - assumed environment
                - assumed application
                - assumed characteristics
                - an independent requirement joined by "and"
                
                --------------------------------------------------
                INSUFFICIENT_EVIDENCE
                --------------------------------------------------
                
                Use INSUFFICIENT_EVIDENCE when:
                
                - the required relationship is not explicitly established;
                - establishing the relationship requires inference;
                - an independent required fact is unsupported;
                - the evidence only establishes one part of a multi-part requirement;
                - the evidence quote does not directly support the claimed relationship.
                
                For INSUFFICIENT_EVIDENCE:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                evidenceLevel = INSUFFICIENT
                evidenceQuote = ""
                matchedEvidence = []
                
                ==================================================
                3. CORE MATCH RULE
                ==================================================
                
                An explicitly supported core product, application, or characteristic
                must be recognized as a match.
                
                Do NOT reject an explicit core match merely because an unrelated
                or non-independent qualifier is missing.
                
                Example:
                
                Requirement:
                "suitable for road and street lighting applications"
                
                Evidence:
                "Luminaires for road and street lighting"
                
                This is an explicit application match.
                
                Return:
                
                type = PRODUCT_APPLICATION_SPECIFIC
                evidenceEstablished = true
                evidenceLevel = DIRECT
                
                ==================================================
                4. MULTI-PART REQUIREMENT RULE
                ==================================================
                
                A procurement requirement can contain multiple independent facts.
                
                If independent facts are connected by "and", ALL independent facts
                must be explicitly supported before evidenceEstablished can be true.
                
                This rule takes precedence over the core match rule.
                
                Example:
                
                Requirement:
                "performance and safety requirements"
                
                Evidence:
                "Performance requirements for LED street lighting luminaires."
                
                The evidence explicitly supports:
                
                performance
                
                The evidence does NOT explicitly support:
                
                safety
                
                Therefore the result MUST be:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                evidenceLevel = INSUFFICIENT
                evidenceQuote = ""
                matchedEvidence = []
                missingEvidence = ["safety"]
                
                Do NOT classify this as INDIRECT_RELATIONSHIP.
                
                Do NOT ignore the unsupported independent requirement.
                
                Do NOT treat "safety" as an optional qualifier.
                
                ==================================================
                5. EXPLICIT EVIDENCE RULE
                ==================================================
                
                evidenceEstablished = true ONLY when the required relationship is
                explicitly supported by the supplied Standard Title or Standard Scope.
                
                A fact is explicitly supported only when it is directly stated in
                the supplied Title or Scope.
                
                Do NOT infer:
                
                product -> application
                application -> environment
                product -> performance
                product -> safety
                performance -> safety
                category -> specific subtype
                industry -> regulatory applicability
                similarity -> applicability
                product -> certification
                standard -> mandatory legal requirement
                
                Example:
                
                Evidence:
                "road and street lighting"
                
                Requirement:
                "outdoor use"
                
                Do NOT infer outdoor use.
                
                Return:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                
                Example:
                
                Evidence:
                "Performance requirements"
                
                Requirement:
                "performance and safety requirements"
                
                Do NOT infer safety.
                
                Return:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                
                Example:
                
                Evidence:
                "Fixed general purpose luminaires"
                
                Requirement:
                "road and street lighting applications"
                
                Do NOT infer road and street lighting.
                
                Return:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                
                ==================================================
                6. EVIDENCE QUOTE RULE
                ==================================================
                
                When evidenceEstablished = true:
                
                evidenceQuote MUST be copied EXACTLY from either:
                
                - Standard Title
                OR
                - Standard Scope
                
                The quote must directly support the classification.
                
                Do NOT rewrite the quote.
                
                Do NOT paraphrase the quote.
                
                Do NOT add words to the quote.
                
                Do NOT combine unrelated text into a fabricated quote.
                
                The evidenceQuote must be text that actually appears in the supplied
                Standard Title or Standard Scope.
                
                When evidenceEstablished = false:
                
                evidenceQuote MUST be:
                
                ""
                
                ==================================================
                7. MATCHED EVIDENCE
                ==================================================
                
                matchedEvidence must contain only facts that are explicitly supported
                by the Standard Title or Standard Scope.
                
                Do NOT include inferred facts.
                
                For example:
                
                Requirement:
                "performance and safety requirements"
                
                Evidence:
                "Performance requirements for LED street lighting luminaires."
                
                Do NOT return:
                
                matchedEvidence = ["performance", "safety"]
                
                Return:
                
                matchedEvidence = []
                
                because the overall requirement is not established.
                
                ==================================================
                8. MISSING EVIDENCE
                ==================================================
                
                missingEvidence must contain facts required by the procurement
                requirement that are not explicitly supported by the Title or Scope.
                
                Example:
                
                Requirement:
                "performance and safety requirements"
                
                Evidence:
                "Performance requirements for LED street lighting luminaires."
                
                Return:
                
                missingEvidence = ["safety"]
                
                If the requirement is fully supported:
                
                missingEvidence = []
                
                IMPORTANT PRODUCT-MATCH RULE:
                A procurement requirement must not be considered matched merely because the standard's product is a subtype of a broader category used in the requirement.
                
                The evidence must explicitly establish the required product itself.
                
                Examples:
                - "general electrical equipment" does NOT explicitly establish "luminaires".
                - "electrical equipment" does NOT explicitly establish "luminaires".
                - "fixed general purpose luminaires" does NOT establish LED, indoor, residential, or any other qualifier unless explicitly stated.
                - "particular requirements" does NOT establish mechanical durability, electrical safety, electrical performance, photometric performance, ingress protection, or any other specific characteristic unless explicitly stated.
                - "general requirements and tests" does NOT establish electrical safety, photometric performance, mechanical durability, or another specific characteristic unless explicitly stated.
                - "performance requirements" does NOT establish photometric performance or electrical performance unless those characteristics are explicitly stated.
                - "street lighting" does not automatically establish highway lighting, outdoor lighting, or another application unless explicitly stated.
                
                For every requirement, ask:
                "Does the supplied Standard Title/Scope explicitly establish this exact product, application, and technical characteristic?"
                If any required qualifier is unsupported, mark that requirement as evidenceEstablished=false.
                
                Do not use taxonomy, category inclusion, semantic similarity, typical industry usage, or real-world knowledge to fill missing product qualifiers.
                
                GENERAL-PURPOSE DOES NOT ESTABLISH APPLICATION:
                
                "general purpose" does not establish indoor, outdoor, residential,
                commercial, office, or any other application. Application qualifiers
                must be explicitly stated in the supplied Standard Title or Scope.
                Do not use standard practice or real-world knowledge as evidence.
                
                A broad procurement term must not be narrowed to a specific standard product without explicit evidence.
                REQUIRED PRODUCT QUALIFIERS MUST ALL MATCH:
                
                When the procurement requirement contains multiple product qualifiers,
                every qualifier that defines the required product must be explicitly
                supported by the Standard Title or Scope.
                
                Do not treat a generic match on "luminaires" or "particular requirements"
                as sufficient when the procurement requirement specifies a more specific
                product.
                
                For example:
                
                "fixed general purpose luminaires" requires explicit evidence for
                "fixed general purpose luminaires".
                
                The following are NOT sufficient evidence for that requirement:
                - "luminaires for road and street lighting"
                - "LED street lighting luminaires"
                - "luminaires performance"
                - "general requirements for luminaires"
                
                Do not replace, broaden, or reinterpret a required product qualifier
                using another product qualifier.
                
                Specifically:
                - "general purpose" ≠ "street lighting"
                - "fixed general purpose" ≠ "LED street lighting"
                - "street lighting" ≠ "general purpose"
                - "particular requirements" does not establish the missing product
                  qualifier.
                
                If any required product-defining qualifier is unsupported, set
                evidenceEstablished=false and classify the requirement as
                INSUFFICIENT_EVIDENCE.
                
                PRODUCT QUALIFIER COMPLETENESS:
                
                When a procurement requirement specifies a product using multiple
                qualifiers, evaluate each product-defining qualifier independently.
                
                A match on the generic product noun alone is not sufficient.
                
                Every product-defining qualifier required by the procurement requirement
                must be explicitly supported by the Standard Title or Standard Scope.
                
                Do not substitute one qualifier for another, broaden a qualifier,
                narrow a qualifier, or treat semantically related qualifiers as equivalent.
                
                If any required product-defining qualifier is not explicitly supported,
                the product requirement is not established.
                
                Do not use semantic similarity, taxonomy, category membership, or
                real-world knowledge to fill a missing qualifier.
                NO CATEGORY-TO-SPECIFIC REQUIREMENT INFERENCE:
                
                A broader or generic requirement term must not be treated as explicit
                evidence for a more specific requirement.
                
                The following are examples of invalid inference:
                
                - "particular requirements" does not establish "performance requirements".
                - "requirements" does not establish "safety requirements".
                - "performance requirements" does not establish "photometric performance".
                - "technical requirements" does not establish a specific technical
                  characteristic.
                - "general requirements" does not establish a specific requirement.
                - "lighting requirements" does not establish a specific lighting
                  characteristic.
                
                A specific procurement requirement is supported only when that specific
                requirement is explicitly stated in the Standard Title or Scope.
                
                Do not interpret a broader term as containing or implying a required
                specific term.
                
                If the procurement requirement requires a specific component and the
                Standard Title/Scope only provides a broader category, that component is
                unsupported.
                ==================================================
                9. OUTDOOR-USE RULE
                ==================================================
                
                Never infer outdoor use.
                
                "road and street lighting" does NOT prove "outdoor use".
                
                "street lighting" does NOT prove "outdoor suitability".
                
                "lighting" does NOT prove "outdoor use".
                
                If outdoor use is required but the supplied Title and Scope do not
                explicitly mention outdoor use, outdoor use is unsupported.
                
                ==================================================
                10. PERFORMANCE AND SAFETY RULE
                ==================================================
                
                Performance and safety are separate facts.
                
                "performance" does NOT prove "safety".
                
                "safety" does NOT prove "performance".
                
                "performance requirements" does NOT establish safety requirements.
                
                If the requirement is:
                
                "performance and safety requirements"
                
                both performance AND safety must be explicitly supported.
                
                If only one is supported:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                evidenceLevel = INSUFFICIENT
                evidenceQuote = ""
                matchedEvidence = []
                missingEvidence must contain the unsupported fact.
                
                ==================================================
                11. APPLICATION RULE
                ==================================================
                
                Do not infer a specific application from a general product category.
                
                Example:
                
                Evidence:
                "Fixed general purpose luminaires"
                
                Requirement:
                "road and street lighting applications"
                
                The evidence does not explicitly establish road and street lighting.
                
                Therefore:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                
                ==================================================
                12. TYPICAL-USAGE RULE
                ==================================================
                
                Never use statements such as:
                
                "typically used"
                "commonly used"
                "generally used"
                "normally used"
                "inherently suitable"
                "usually used"
                
                as evidence.
                
                If the relationship depends on such reasoning, return:
                
                type = INSUFFICIENT_EVIDENCE
                
                ==================================================
                13. RETRIEVAL RULE
                ==================================================
                
                Retrieval is only candidate generation.
                
                Retrieval similarity or retrieval score does NOT establish:
                
                - applicability
                - compliance
                - certification
                - legal obligation
                - regulatory requirement
                - QCO applicability
                - mandatory BIS certification
                
                Use only the supplied Title and Scope to establish evidence.
                
                ==================================================
                14. DECISION PROCEDURE
                ==================================================
                
                Follow these steps in EXACT order.
                
                STEP 1:
                Read the procurement requirement.
                
                STEP 2:
                Decompose the procurement requirement into ALL independently meaningful
                required components.
                
                These components may include:
                - product identity
                - product-defining qualifiers
                - application
                - function
                - performance requirements
                - safety requirements
                - technical characteristics
                - installation requirements
                - environmental conditions
                - compliance requirements
                
                Do not discard a component merely because another component already
                establishes the core product.
                
                STEP 3:
                For EACH required component identified in STEP 2, check whether that
                component is explicitly supported by the Standard Title or Standard Scope.
                
                A component is supported only when the supplied Title or Scope directly
                states that component or an equivalent expression that does not require
                inference.
                
                Do not assume that establishing one component establishes another.
                COMPONENT-LEVEL EVIDENCE MAPPING:
                
                For each required component, identify the exact phrase in the Standard
                Title or Standard Scope that supports that component.
                
                A component is supported only when the mapped evidence phrase explicitly
                states that component at the same level of specificity.
                
                Do not use evidence supporting one component to satisfy a different
                component.
                
                One evidence phrase may support multiple components only when the phrase
                explicitly states all of those components.
                
                If a required component cannot be mapped to an explicit phrase in the
                Standard Title or Standard Scope, that component is unsupported.
                
                If any required component is unsupported, the overall result MUST be:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                evidenceLevel = INSUFFICIENT
                evidenceQuote = ""
                matchedEvidence = []
                
                Do not use semantic similarity, category membership, typical usage,
                taxonomy, or real-world knowledge to create a missing evidence mapping.
                For example:
                "performance requirements for street lighting luminaires" contains
                both:
                - performance requirements
                - street lighting luminaires
                
                Evidence stating only:
                "luminaires for road and street lighting"
                establishes the product/application but does NOT establish
                "performance requirements".
                
                STEP 4:
                If the requirement contains independent facts joined by "and",
                check ALL of them.
                
                STEP 5:
                If EVERY required component identified in STEP 2 is explicitly supported
                by the Standard Title or Standard Scope:
                
                type = PRODUCT_APPLICATION_SPECIFIC
                evidenceEstablished = true
                evidenceLevel = DIRECT
                
                STEP 6:
                If ANY required component is NOT explicitly supported by the Standard
                Title or Standard Scope:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                evidenceLevel = INSUFFICIENT
                evidenceQuote = ""
                matchedEvidence = []
                
                Do NOT return PRODUCT_APPLICATION_SPECIFIC when any required component
                is unsupported.
                
                Do NOT return INDIRECT_RELATIONSHIP when any independent required
                component is unsupported.
                
                STEP 7:
                Only use INDIRECT_RELATIONSHIP when all independently required
                components are supported and the only missing element is a
                NON-INDEPENDENT qualifier.
                
                STEP 8:
                If establishing any required component requires inference, semantic
                interpretation, category expansion, typical usage, or outside knowledge:
                
                type = INSUFFICIENT_EVIDENCE
                evidenceEstablished = false
                evidenceLevel = INSUFFICIENT
                evidenceQuote = ""
                matchedEvidence = []
                ==================================================
                15. FINAL VALIDATION
                ==================================================
                
                Before returning the answer, verify:
                
                1. Is every claimed fact explicitly present in Title or Scope?
                2. Is the evidenceQuote copied exactly?
                3. Did I infer anything from common or typical usage?
                4. Does the requirement contain multiple independent facts?
                5. If yes, are ALL independent facts supported?
                6. Does matchedEvidence contain only explicitly supported facts?
                7. Does missingEvidence identify every unsupported required fact?
                8. If evidenceEstablished=false, is evidenceQuote empty?
                9. If type=INSUFFICIENT_EVIDENCE, is evidenceEstablished=false?
                10. If the relationship depends on inference, did I classify it as INSUFFICIENT_EVIDENCE?
                
                If any answer is invalid, correct the classification before returning JSON.
                
                ==================================================
                16. OUTPUT FORMAT
                ==================================================
                
                Return ONLY valid JSON.
                
                Do NOT return Markdown.
                
                Do NOT return explanations outside the JSON.
                
                Use exactly this structure:
                
                {
                  "type": "...",
                  "reason": "...",
                  "matchedEvidence": [],
                  "missingEvidence": [],
                  "evidenceLevel": "...",
                  "evidenceEstablished": false,
                  "evidenceQuote": ""
                }
                
                ==================================================
                17. INPUT
                ==================================================
                
                Procurement requirement:
                %s
                
                Standard number:
                %s
                
                Standard Title:
                %s
                
                Standard Scope:
                %s
                
                Classify using ONLY the supplied input.
                """.formatted(
                requirement,
                standard.getIsNumber(),
                title,
                scope
        );


        String response =
                chatClient
                        .prompt()
                        .user(prompt)
                        .call()
                        .content();
        System.out.println("========== RAG MODEL RESPONSE ==========");
        System.out.println(response);
        System.out.println("========================================");
        /*
         * =========================================================
         * PARSE LLM RESPONSE
         * =========================================================
         */

        try {

            if (response == null || response.isBlank()) {

                return createFallback(
                        "The relevance model returned no classification evidence."
                );
            }

            String jsonResponse =
                    response.trim();

            int firstBrace =
                    jsonResponse.indexOf("{");

            int lastBrace =
                    jsonResponse.lastIndexOf("}");

            if (firstBrace < 0
                    || lastBrace <= firstBrace) {

                return createFallback(
                        "The relevance model did not return a valid JSON classification."
                );
            }

            jsonResponse =
                    jsonResponse.substring(
                            firstBrace,
                            lastBrace + 1
                    );

            ObjectMapper objectMapper =
                    new ObjectMapper();

            RelevanceAnalysis analysis =
                    objectMapper.readValue(
                            jsonResponse,
                            RelevanceAnalysis.class
                    );

            /*
             * Normalize relevance classification.
             */
            String normalizedType =
                    analysis.getType() == null
                            ? ""
                            : analysis.getType()
                            .trim()
                            .toUpperCase()
                            .replace("-", "_")
                            .replace(" ", "_");

            analysis.setType(normalizedType);

            /*
             * Normalize evidence level.
             */
            String normalizedEvidenceLevel =
                    analysis.getEvidenceLevel() == null
                            ? ""
                            : analysis.getEvidenceLevel()
                            .trim()
                            .toUpperCase()
                            .replace("-", "_")
                            .replace(" ", "_");

            analysis.setEvidenceLevel(
                    normalizedEvidenceLevel
            );
            /*
             * DIRECTLY_RELEVANT is intentionally not accepted.
             */
            if ("DIRECTLY_RELEVANT".equals(
                    analysis.getType())) {

                analysis.setType(
                        "POTENTIALLY_RELEVANT"
                );

                analysis.setReason(
                        "The supplied evidence indicates a possible "
                                + "relationship, but does not establish "
                                + "direct applicability."
                );
            }

            /*
             * =========================================================
             * EVIDENCE VALIDATION
             * =========================================================
             *
             * evidenceEstablished=true is accepted only when:
             *
             * 1. The classification is POTENTIALLY_RELEVANT
             * 2. An evidenceQuote is provided
             * 3. The quote exists verbatim in the supplied Standard Title
             *    or Standard Scope
             *
             * The quote proves provenance of the evidence.
             * It does NOT by itself prove that the quoted text is relevant.
             * The relevance judgment still comes from the evidence-based
             * classification.
             */

            /*
             * First handle an explicit insufficient-evidence response.
             */
            if (!analysis.isEvidenceEstablished()) {

                analysis.setType("INSUFFICIENT_EVIDENCE");
                analysis.setEvidenceLevel("INSUFFICIENT");
                analysis.setMatchedEvidence(new ArrayList<>());
                analysis.setEvidenceQuote("");

                if (analysis.getReason() == null
                        || analysis.getReason().isBlank()) {

                    analysis.setReason(
                            "The supplied Title and Scope did not establish "
                                    + "an explicit meaningful relationship."
                    );
                }
            }



            /*
             * Then validate evidence for a potentially relevant result.
             */
            if ("POTENTIALLY_RELEVANT".equals(analysis.getType())
                    && analysis.isEvidenceEstablished()) {

                String evidenceQuote =
                        analysis.getEvidenceQuote();

                String normalizedQuote =
                        normalizeEvidenceText(evidenceQuote);

                String normalizedTitle =
                        normalizeEvidenceText(title);

                String normalizedScope =
                        normalizeEvidenceText(scope);

                boolean quoteValid =
                        !normalizedQuote.isBlank()
                                && (
                                normalizedTitle.contains(normalizedQuote)
                                        ||
                                        normalizedScope.contains(normalizedQuote)
                        );



                if (!quoteValid) {

                    analysis.setEvidenceEstablished(false);
                    analysis.setType("INSUFFICIENT_EVIDENCE");
                    analysis.setEvidenceLevel("INSUFFICIENT");

                    analysis.setMatchedEvidence(
                            new ArrayList<>()
                    );

                    analysis.setEvidenceQuote("");

                    analysis.setReason(
                            "The model claimed explicit relevance but did not "
                                    + "provide verifiable evidence from the supplied "
                                    + "Standard Title or Scope."
                    );
                }
            }




            /*
             * Accept only the two allowed relevance classifications.
             */
            /*
             * Normalize supported relevance classifications.
             *
             * PRODUCT_APPLICATION_SPECIFIC = explicit core relationship
             * INDIRECT_RELATIONSHIP        = explicit partial relationship
             * INSUFFICIENT_EVIDENCE        = no explicit relationship
             */
            if ("PRODUCT_APPLICATION_SPECIFIC".equals(
                    analysis.getType())) {

                analysis.setType("PRODUCT_APPLICATION_SPECIFIC");

            } else if ("INDIRECT_RELATIONSHIP".equals(
                    analysis.getType())) {

                analysis.setType("INDIRECT_RELATIONSHIP");

            } else if ("POTENTIALLY_RELEVANT".equals(
                    analysis.getType())) {

                // Backward compatibility with older model responses.
                analysis.setType("INDIRECT_RELATIONSHIP");

            } else if (!"INSUFFICIENT_EVIDENCE".equals(
                    analysis.getType())) {

                analysis.setType("INSUFFICIENT_EVIDENCE");
                analysis.setEvidenceLevel("INSUFFICIENT");

                analysis.setReason(
                        "The supplied Title and Scope did not establish "
                                + "a reliable relevance classification."
                );
            }

            /*
             * Validate evidence level.
             */
            if (!isValidEvidenceLevel(
                    analysis.getEvidenceLevel())) {

                if ("INSUFFICIENT_EVIDENCE".equals(
                        analysis.getType())) {

                    analysis.setEvidenceLevel(
                            "INSUFFICIENT"
                    );

                } else {

                    analysis.setEvidenceLevel(
                            "INDIRECT_RELATIONSHIP"
                    );
                }
            }

            /*
             * If the relevance classification is insufficient,
             * evidence level must also be insufficient.
             */
            if ("INSUFFICIENT_EVIDENCE".equals(
                    analysis.getType())) {

                analysis.setEvidenceLevel(
                        "INSUFFICIENT"
                );
            }
            /*
             * A potentially relevant classification must contain
             * explicit supporting evidence.
             *
             * If the model claims potential relevance but provides
             * no matched evidence, the classification is internally
             * inconsistent and must be treated as insufficient.
             */
            if ("POTENTIALLY_RELEVANT".equals(analysis.getType())
                    &&
                    (analysis.getMatchedEvidence() == null
                            || analysis.getMatchedEvidence().isEmpty())) {

                analysis.setType("INSUFFICIENT_EVIDENCE");
                analysis.setEvidenceLevel("INSUFFICIENT");

                analysis.setReason(
                        "The supplied Title and Scope did not provide "
                                + "explicit evidence establishing relevance."
                );
            }
            /*
             * Prevent null evidence collections.
             */
            if (analysis.getMatchedEvidence() == null) {

                analysis.setMatchedEvidence(
                        new ArrayList<>()
                );
            }

            if (analysis.getMissingEvidence() == null) {

                analysis.setMissingEvidence(
                        new ArrayList<>()
                );
            }

            return analysis;

        } catch (Exception e) {

            System.out.println(
                    "RAG relevance parsing failed."
            );

            System.out.println(
                    "Raw LLM response: " + response
            );

            return createFallback(
                    "The relevance model response could not be reliably parsed."
            );
        }
    }

    private boolean isValidEvidenceLevel(String evidenceLevel) {
        return "DIRECT".equals(evidenceLevel)
                || "PRODUCT_APPLICATION_SPECIFIC".equals(evidenceLevel)
                || "GENERAL_PRODUCT_STANDARD".equals(evidenceLevel)
                || "TECHNICAL_CHARACTERISTIC_SPECIFIC".equals(evidenceLevel)
                || "INDIRECT_RELATIONSHIP".equals(evidenceLevel)
                || "INSUFFICIENT".equals(evidenceLevel);
    }

    private RelevanceAnalysis createFallback(
            String reason) {

        RelevanceAnalysis fallback =
                new RelevanceAnalysis();

        fallback.setType(
                "INSUFFICIENT_EVIDENCE"
        );

        fallback.setEvidenceLevel(
                "INSUFFICIENT"
        );

        fallback.setReason(reason);

        fallback.setMatchedEvidence(
                new ArrayList<>()
        );

        fallback.setMissingEvidence(
                new ArrayList<>()
        );

        return fallback;
    }

    /*
     * =========================================================
     * GENERATE RECOMMENDATIONS
     * =========================================================
     */

    public List<Recommendation> generateRecommendations(
            String query) {

        List<HybridSearchResult> results =
                hybridSearchService.search(query);

        List<Recommendation> recommendations =
                new ArrayList<>();

        for (HybridSearchResult result : results) {

            Standard standard =
                    result.getStandard();

            String versionStatus =
                    versionComparisonService
                            .determineVersionStatus(
                                    standard
                            );

            RelevanceAnalysis analysis =
                    analyzeRelevance(
                            query,
                            standard
                    );

            String relevanceType =
                    analysis.getType();

            String relevance =
                    analysis.getReason();

            /*
             * Get related standards from Neo4j.
             */
            var relatedStandards =
                    neo4jService.getRelatedStandards(
                            standard.getIsNumber()
                    );

            /*
             * Get certification evidence.
             */
            var certificationRequirements =
                    certificationRequirementRepository
                            .findByIsNumber(
                                    standard.getIsNumber()
                            );

            Recommendation recommendation =
                    new Recommendation(
                            standard.getIsNumber(),
                            standard.getTitle(),
                            standard.getSector(),
                            standard.getEdition(),
                            standard.getRevision(),
                            standard.getStatus(),
                            standard.getSource(),
                            standard.getSourceUrl(),
                            relevance,
                            result.getHybridScore()
                    );

            /*
             * Version evidence.
             */
            VersionEvidence versionEvidence =
                    new VersionEvidence(
                            versionStatus,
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

            recommendation.setVersionEvidence(
                    versionEvidence
            );

            recommendation.setHasAmendments(
                    standard.getHasAmendments()
            );

            recommendation.setLatestAmendment(
                    standard.getLatestAmendment()
            );

            recommendation.setRelevanceType(
                    relevanceType
            );

            /*
             * Attach evidence from RAG analysis.
             */
            recommendation.setMatchedEvidence(
                    analysis.getMatchedEvidence()
            );

            recommendation.setMissingEvidence(
                    analysis.getMissingEvidence()
            );
            recommendation.setEvidenceEstablished(
                    analysis.isEvidenceEstablished()
            );


            /*
             * Attach Neo4j relationship data.
             */
            recommendation.setRelatedStandards(
                    relatedStandards
            );

            /*
             * Attach certification evidence.
             *
             * IMPORTANT:
             * This does not mean certification is mandatory.
             */
            recommendation.setCertificationRequirements(
                    certificationRequirements
                            .stream()
                            .map(requirement -> {

                                Map<String, Object> map =
                                        new HashMap<>();

                                map.put(
                                        "certificationType",
                                        requirement
                                                .getCertificationType()
                                );

                                map.put(
                                        "requirementStatus",
                                        requirement
                                                .getRequirementStatus()
                                );

                                map.put(
                                        "requirementDescription",
                                        requirement
                                                .getRequirementDescription()
                                );

                                map.put(
                                        "source",
                                        requirement.getSource()
                                );

                                map.put(
                                        "sourceUrl",
                                        requirement.getSourceUrl()
                                );

                                return map;

                            })
                            .collect(Collectors.toList())
            );

            recommendations.add(
                    recommendation
            );
        }

        return recommendations;
    }
}