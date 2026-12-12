package com.example.standards.controller;

import com.example.standards.service.EmbeddingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/embedding")
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @PostMapping
    public float[] generateEmbedding(@RequestBody String text) {
        return embeddingService.generateEmbedding(text);
    }
}