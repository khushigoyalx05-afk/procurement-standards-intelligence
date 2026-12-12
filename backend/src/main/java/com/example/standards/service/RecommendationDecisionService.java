package com.example.standards.service;

import com.example.standards.dto.StandardRequirementEvidence;
import org.springframework.stereotype.Service;

@Service
public class RecommendationDecisionService {
    public String determineStatus(
            StandardRequirementEvidence evidence) {

        if (evidence == null) {
            return "INSUFFICIENT_EVIDENCE";
        }

        double coverage =
                evidence.getCoverage();

        if (coverage <= 0) {
            return "INSUFFICIENT_EVIDENCE";
        }

        String relevanceType =
                evidence.getRelevanceType();

        /*
         * Product/application-specific evidence means
         * the supplied standard explicitly addresses the
         * procurement requirement.
         *
         * This does not establish legal or regulatory
         * applicability.
         */
        if ("PRODUCT_APPLICATION_SPECIFIC".equals(relevanceType)) {

            if (coverage >= 1.0) {
                return "RECOMMENDED";
            }

            return "POTENTIAL";
        }

        /*
         * Indirect relationship or any other positive
         * evidence remains a potential recommendation.
         */
        if ("INDIRECT_RELATIONSHIP".equals(relevanceType)
                || "POTENTIALLY_RELEVANT".equals(relevanceType)
                || "DIRECTLY_RELEVANT".equals(relevanceType)) {

            return "POTENTIAL";
        }

        return "INSUFFICIENT_EVIDENCE";
    }

}