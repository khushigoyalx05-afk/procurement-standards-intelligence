package com.example.standards.dto;

public class RequirementItem {

    private String category;
    private String requirement;

    public RequirementItem() {
    }

    public RequirementItem(String category, String requirement) {
        this.category = category;
        this.requirement = requirement;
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
}