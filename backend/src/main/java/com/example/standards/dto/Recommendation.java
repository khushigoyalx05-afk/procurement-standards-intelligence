package com.example.standards.dto;

import java.util.Collection;
import java.util.Map;

public class Recommendation {

    private String isNumber;
    private String title;
    private String sector;
    private String edition;
    private String revision;
    private String status;
    private Boolean hasAmendments;
    private String latestAmendment;


    private Collection<Map<String, Object>> certificationRequirements;

    private String relevance;
    private String relevanceType;
    private Double score;

    private String source;
    private String sourceUrl;

    private VersionEvidence versionEvidence;

    private Collection<Map<String, Object>> relatedStandards;

    private Collection<String> matchedEvidence;
    private Collection<String> missingEvidence;
    private boolean evidenceEstablished;


    public Recommendation() {
    }

    public Recommendation(
            String isNumber,
            String title,
            String sector,
            String edition,
            String revision,
            String status,
            String source,
            String sourceUrl,
            String relevance,
            Double score) {

        this.isNumber = isNumber;
        this.title = title;
        this.sector = sector;
        this.edition = edition;
        this.revision = revision;
        this.status = status;
        this.source = source;
        this.sourceUrl = sourceUrl;
        this.relevance = relevance;
        this.score = score;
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

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public String getRevision() {
        return revision;
    }

    public void setRevision(String revision) {
        this.revision = revision;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getHasAmendments() {
        return hasAmendments;
    }

    public void setHasAmendments(Boolean hasAmendments) {
        this.hasAmendments = hasAmendments;
    }

    public String getLatestAmendment() {
        return latestAmendment;
    }

    public void setLatestAmendment(String latestAmendment) {
        this.latestAmendment = latestAmendment;
    }

    public Collection<Map<String, Object>> getCertificationRequirements() {
        return certificationRequirements;
    }

    public void setCertificationRequirements(
            Collection<Map<String, Object>> certificationRequirements) {

        this.certificationRequirements = certificationRequirements;
    }

    public String getRelevance() {
        return relevance;
    }

    public void setRelevance(String relevance) {
        this.relevance = relevance;
    }

    public String getRelevanceType() {
        return relevanceType;
    }

    public void setRelevanceType(String relevanceType) {
        this.relevanceType = relevanceType;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public VersionEvidence getVersionEvidence() {
        return versionEvidence;
    }

    public void setVersionEvidence(VersionEvidence versionEvidence) {
        this.versionEvidence = versionEvidence;
    }

    public Collection<Map<String, Object>> getRelatedStandards() {
        return relatedStandards;
    }

    public void setRelatedStandards(
            Collection<Map<String, Object>> relatedStandards) {

        this.relatedStandards = relatedStandards;
    }

    public Collection<String> getMatchedEvidence() {
        return matchedEvidence;
    }

    public void setMatchedEvidence(
            Collection<String> matchedEvidence) {

        this.matchedEvidence = matchedEvidence;
    }

    public Collection<String> getMissingEvidence() {
        return missingEvidence;
    }

    public void setMissingEvidence(
            Collection<String> missingEvidence) {

        this.missingEvidence = missingEvidence;
    }

    public boolean isEvidenceEstablished() {
        return evidenceEstablished;
    }

    public void setEvidenceEstablished(boolean evidenceEstablished) {
        this.evidenceEstablished = evidenceEstablished;
    }
}