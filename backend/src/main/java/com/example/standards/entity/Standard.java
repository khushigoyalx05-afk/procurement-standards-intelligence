
package com.example.standards.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "standards")
public class Standard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @NotBlank(message = "IS number is required")
    @Column(unique = true, nullable = false)
    private String isNumber;

    @NotBlank(message = "Title is required")
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String scope;

    private String edition;
    private String revision;
    private String status;

    @Column(columnDefinition = "TEXT")
    private String statusEvidence;

    @NotBlank(message = "Sector is required")
    private String sector;

    @Column(columnDefinition = "TEXT")
    private String source;

    @Column(columnDefinition = "TEXT")
    private String sourceUrl;

    @Column(nullable = false)
    private Boolean hasAmendments = false;

    private String latestAmendment;

    public Standard() {
    }

    public Long getId() {
        return id;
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

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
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
    public String getRevision() {
        return revision;
    }

    public void setRevision(String revision) {
        this.revision = revision;
    }
    public String getStatusEvidence() {
        return statusEvidence;
    }
    public void setStatusEvidence(String statusEvidence) {
        this.statusEvidence = statusEvidence;
    }
}