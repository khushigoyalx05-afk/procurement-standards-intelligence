package com.example.standards.controller;

import com.example.standards.dto.HybridSearchResult;
import com.example.standards.service.HybridSearchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/hybrid")
public class HybridSearchController {

    private final HybridSearchService hybridSearchService;

    public HybridSearchController(
            HybridSearchService hybridSearchService) {
        this.hybridSearchService = hybridSearchService;
    }

    @GetMapping("/search")
    public List<HybridSearchResult> search(
            @RequestParam String query) {

        return hybridSearchService.search(query);
    }
}