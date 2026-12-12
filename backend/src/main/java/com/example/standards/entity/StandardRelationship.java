package com.example.standards.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "standard_relationships")
public class StandardRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sourceIsNumber;

    @Column(nullable = false)
    private String targetIsNumber;

    @Column(nullable = false)
    private String relationshipType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String source;

    @Column(columnDefinition = "TEXT")
    private String sourceUrl;

    @Column(nullable = false)
    private String evidenceStatus;

    public StandardRelationship() {
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getSourceIsNumber() {
        return sourceIsNumber;
    }

    public String getTargetIsNumber() {
        return targetIsNumber;
    }

    public String getRelationshipType() {
        return relationshipType;
    }

    public String getDescription() {
        return description;
    }

    public String getSource() {
        return source;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getEvidenceStatus() {
        return evidenceStatus;
    }

    // Setters

    public void setSourceIsNumber(String sourceIsNumber) {
        this.sourceIsNumber = sourceIsNumber;
    }

    public void setTargetIsNumber(String targetIsNumber) {
        this.targetIsNumber = targetIsNumber;
    }

    public void setRelationshipType(String relationshipType) {
        this.relationshipType = relationshipType;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public void setEvidenceStatus(String evidenceStatus) {
        this.evidenceStatus = evidenceStatus;
    }
}