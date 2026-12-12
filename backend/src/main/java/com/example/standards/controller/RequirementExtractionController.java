package com.example.standards.controller;

import com.example.standards.service.RequirementExtractionService;
import org.springframework.web.bind.annotation.*;
import com.example.standards.dto.RequirementExtractionResult;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/requirements")
public class RequirementExtractionController {

    private final RequirementExtractionService requirementExtractionService;

    public RequirementExtractionController(
            RequirementExtractionService requirementExtractionService) {
        this.requirementExtractionService = requirementExtractionService;
    }

    @PostMapping("/extract")
    public RequirementExtractionResult extractRequirements(
            @RequestBody Map<String, String> request) {

        String documentText = request.get("text");

        if (documentText == null || documentText.isBlank()) {
            throw new IllegalArgumentException("Document text is required");

        }

        return requirementExtractionService
                .extractRequirements(documentText);
    }
}