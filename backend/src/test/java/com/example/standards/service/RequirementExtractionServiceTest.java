package com.example.standards.service;

import com.example.standards.dto.RequirementExtractionResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RequirementExtractionServiceTest {

    @Autowired
    private RequirementExtractionService service;

    @Test
    void shouldExtractProductRequirement() {

        RequirementExtractionResult result =
                service.extractRequirements(
                        "LED street lighting luminaire"
                );

        assertNotNull(result);
        assertNotNull(result.getProduct());
        assertFalse(result.getProduct().isBlank());

        assertNotNull(result.getRequirements());
        assertFalse(result.getRequirements().isEmpty());
    }
}