package com.example.standards.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class LanguageProcessingServiceTest {

    @Autowired
    private LanguageProcessingService service;

    @Test
    void shouldKeepEnglishQueryUnchanged() {

        String query = "LED street lighting luminaire";

        String result = service.normalizeQuery(query);

        assertEquals(query, result);
    }
}