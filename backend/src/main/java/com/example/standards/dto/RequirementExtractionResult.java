package com.example.standards.dto;

import java.util.ArrayList;
import java.util.List;

public class RequirementExtractionResult {

    private String product;
    private List<RequirementItem> requirements = new ArrayList<>();

    public RequirementExtractionResult() {
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public List<RequirementItem> getRequirements() {
        return requirements;
    }

    public void setRequirements(List<RequirementItem> requirements) {
        this.requirements =
                requirements != null
                        ? requirements
                        : new ArrayList<>();
    }
}