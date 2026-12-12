package com.example.standards.controller;

import com.example.standards.dto.Recommendation;
import com.example.standards.service.RagService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@CrossOrigin
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/recommend")
    public List<Recommendation> recommend(
            @RequestParam String query) {

        return ragService.generateRecommendations(query);
    }
}