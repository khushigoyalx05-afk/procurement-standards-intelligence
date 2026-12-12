package com.example.standards.controller;

import com.example.standards.service.VectorStoreService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vector")
public class VectorStoreController {

    private final VectorStoreService vectorStoreService;

    public VectorStoreController(VectorStoreService vectorStoreService) {
        this.vectorStoreService = vectorStoreService;
    }

    @PostMapping("/add")
    public String addStandard(
            @RequestParam String isNumber,
            @RequestParam String title,
            @RequestParam String scope,
            @RequestParam String sector) {

        vectorStoreService.addStandard(
                isNumber,
                title,
                scope,
                sector
        );

        return "Standard added to vector database";
    }

    @GetMapping("/search")
    public List<Document> search(@RequestParam String query) {
        return vectorStoreService.search(query);
    }

    @GetMapping("/recommend")
    public List<Document> recommend(@RequestParam String query) {
        return vectorStoreService.search(query);
    }
}