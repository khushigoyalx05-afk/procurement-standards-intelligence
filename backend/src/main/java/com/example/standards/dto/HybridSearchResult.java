package com.example.standards.dto;

import com.example.standards.entity.Standard;

public class HybridSearchResult {

    private Standard standard;
    private Double hybridScore;

    public HybridSearchResult() {
    }

    public HybridSearchResult(Standard standard, Double hybridScore) {
        this.standard = standard;
        this.hybridScore = hybridScore;
    }

    public Standard getStandard() {
        return standard;
    }

    public void setStandard(Standard standard) {
        this.standard = standard;
    }

    public Double getHybridScore() {
        return hybridScore;
    }

    public void setHybridScore(Double hybridScore) {
        this.hybridScore = hybridScore;
    }
}