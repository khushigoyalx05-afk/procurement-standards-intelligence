package com.example.standards.dto;

import java.util.*;
import com.example.standards.dto.VersionEvidence;

public class StandardRequirementEvidence {

    private String isNumber;
    private String title;

    private List<RequirementMatch> matchedRequirements =
            new ArrayList<>();

    // Retrieval-support metrics
    private int matchedRequirementCount;
    private double bestScore;
    private double averageScore;
    private double coverage;

    private String relevanceType;
    private String relevanceReason;
    private String evidenceLevel;

    private String recommendationStatus;

    private Collection<Map<String, Object>> relatedStandards;
    private VersionEvidence versionEvidence;
    private Collection<Map<String, Object>> certificationRequirements;

    private int totalRequirements;


    public StandardRequirementEvidence() {
    }

    public StandardRequirementEvidence(
            String isNumber,
            String title) {

        this.isNumber = isNumber;
        this.title = title;
    }

    public String getIsNumber() {
        return isNumber;
    }

    public void setIsNumber(String isNumber) {
        this.isNumber = isNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<RequirementMatch> getMatchedRequirements() {
        return matchedRequirements;
    }

    public void setMatchedRequirements(
            List<RequirementMatch> matchedRequirements) {

        this.matchedRequirements = matchedRequirements;

        recalculateMetrics();
    }

    public int getMatchedRequirementCount() {
        return matchedRequirementCount;
    }

    public void setMatchedRequirementCount(
            int matchedRequirementCount) {

        this.matchedRequirementCount = matchedRequirementCount;
    }

    public double getBestScore() {
        return bestScore;
    }

    public void setBestScore(double bestScore) {
        this.bestScore = bestScore;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public double getCoverage() {
        return coverage;
    }

    public void setCoverage(double coverage) {
        this.coverage = coverage;
    }

    public String getRelevanceType() {
        return relevanceType;
    }

    public void setRelevanceType(String relevanceType) {
        this.relevanceType = relevanceType;
    }

    public String getRelevanceReason() {
        return relevanceReason;
    }

    public void setRelevanceReason(String relevanceReason) {
        this.relevanceReason = relevanceReason;
    }

    public String getEvidenceLevel() {
        return evidenceLevel;
    }

    public void setEvidenceLevel(String evidenceLevel) {
        this.evidenceLevel = evidenceLevel;
    }

    public String getRecommendationStatus() {
        return recommendationStatus;
    }

    public void setRecommendationStatus(String recommendationStatus) {
        this.recommendationStatus = recommendationStatus;
    }

    public Collection<Map<String, Object>> getRelatedStandards() {
        return relatedStandards;
    }

    public void setRelatedStandards(
            Collection<Map<String, Object>> relatedStandards) {

        this.relatedStandards = relatedStandards;
    }

    public VersionEvidence getVersionEvidence() {
        return versionEvidence;
    }

    public void setVersionEvidence(
            VersionEvidence versionEvidence) {

        this.versionEvidence = versionEvidence;
    }

    public Collection<Map<String, Object>> getCertificationRequirements() {
        return certificationRequirements;
    }

    public void setCertificationRequirements(
            Collection<Map<String, Object>> certificationRequirements) {

        this.certificationRequirements =
                certificationRequirements;
    }

    public int getTotalRequirements() {
        return totalRequirements;
    }

    public void setTotalRequirements(
            int totalRequirements) {

        this.totalRequirements = totalRequirements;
    }

    public void addMatch(RequirementMatch match) {

        matchedRequirements.add(match);

        recalculateMetrics();
    }

    private void recalculateMetrics() {

        matchedRequirementCount =
                (int) matchedRequirements.stream()
                        .filter(RequirementMatch::isEvidenceEstablished)
                        .count();
        bestScore =
                matchedRequirements.stream()
                        .map(RequirementMatch::getScore)
                        .filter(Objects::nonNull)
                        .mapToDouble(Double::doubleValue)
                        .max()
                        .orElse(0.0);

        averageScore =
                matchedRequirements.stream()
                        .map(RequirementMatch::getScore)
                        .filter(Objects::nonNull)
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
    }
}