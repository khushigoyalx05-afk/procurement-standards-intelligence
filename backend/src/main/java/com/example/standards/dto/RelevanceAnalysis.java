package com.example.standards.dto;

import java.util.ArrayList;
import java.util.List;

public class RelevanceAnalysis {

    private String type;
    private String reason;

    private List<String> matchedEvidence = new ArrayList<>();
    private List<String> missingEvidence = new ArrayList<>();
    private String evidenceLevel;
    private boolean evidenceEstablished;
    private String evidenceQuote;



    public RelevanceAnalysis() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<String> getMatchedEvidence() {
        return matchedEvidence;
    }

    public void setMatchedEvidence(List<String> matchedEvidence) {
        this.matchedEvidence = matchedEvidence;
    }

    public List<String> getMissingEvidence() {
        return missingEvidence;
    }

    public void setMissingEvidence(List<String> missingEvidence) {
        this.missingEvidence = missingEvidence;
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
    public void addMatchedEvidence(String evidence) {
        if (evidence != null && !evidence.isBlank()) {
            matchedEvidence.add(evidence);
        }
    }

    public void addMissingEvidence(String evidence) {
        if (evidence != null && !evidence.isBlank()) {
            missingEvidence.add(evidence);
        }
    }
}