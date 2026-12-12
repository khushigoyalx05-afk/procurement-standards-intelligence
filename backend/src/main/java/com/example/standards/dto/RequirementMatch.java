package com.example.standards.dto;

public class RequirementMatch {

    private String category;
    private String requirement;
    private Double score;

    private String relevanceType;
    private String relevanceReason;
    private String evidenceLevel;
    private boolean evidenceEstablished;
    private String evidenceQuote;

    public RequirementMatch() {
    }

    public RequirementMatch(
            String category,
            String requirement,
            Double score) {

        this.category = category;
        this.requirement = requirement;
        this.score = score;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRequirement() {
        return requirement;
    }

    public void setRequirement(String requirement) {
        this.requirement = requirement;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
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
    public boolean isEvidenceEstablished() {
        return evidenceEstablished;
    }

    public void setEvidenceEstablished(boolean evidenceEstablished) {
        this.evidenceEstablished = evidenceEstablished;
    }
    public String getEvidenceQuote() {
        return evidenceQuote;
    }

    public void setEvidenceQuote(String evidenceQuote) {
        this.evidenceQuote = evidenceQuote;
    }
}