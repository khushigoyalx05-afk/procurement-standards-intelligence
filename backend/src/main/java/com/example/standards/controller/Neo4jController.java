package com.example.standards.controller;

import com.example.standards.service.Neo4jService;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/graph")
public class Neo4jController {

    private final Neo4jService neo4jService;

    public Neo4jController(Neo4jService neo4jService) {
        this.neo4jService = neo4jService;
    }

    @GetMapping("/related")
    public Collection<Map<String, Object>> getRelatedStandards(
            @RequestParam String isNumber) {

        return neo4jService.getRelatedStandards(isNumber);
    }
}