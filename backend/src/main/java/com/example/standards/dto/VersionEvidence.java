package com.example.standards.dto;

public class VersionEvidence {

    private String status;
    private String edition;
    private String revision;
    private Boolean hasAmendments;
    private String latestAmendment;
    private String source;
    private String sourceUrl;
    private String statusEvidence;

    public VersionEvidence(
            String status,
            String edition,
            String revision,
            Boolean hasAmendments,
            String latestAmendment,
            String source,
            String sourceUrl) {

        this.status = status;
        this.edition = edition;
        this.revision = revision;
        this.hasAmendments = hasAmendments;
        this.latestAmendment = latestAmendment;
        this.source = source;
        this.sourceUrl = sourceUrl;
    }

    public String getStatus() {
        return status;
    }

    public String getEdition() {
        return edition;
    }

    public String getRevision() {
        return revision;
    }

    public Boolean getHasAmendments() {
        return hasAmendments;
    }

    public String getLatestAmendment() {
        return latestAmendment;
    }

    public String getSource() {
        return source;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getStatusEvidence() {
        return statusEvidence;
    }

    public void setStatusEvidence(String statusEvidence) {
        this.statusEvidence = statusEvidence;
    }
}