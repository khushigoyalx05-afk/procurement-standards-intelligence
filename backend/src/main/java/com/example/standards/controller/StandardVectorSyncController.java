package com.example.standards.controller;

import com.example.standards.service.StandardVectorSyncService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vector")
public class StandardVectorSyncController {

    private final StandardVectorSyncService syncService;

    public StandardVectorSyncController(StandardVectorSyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/sync")
    public String syncStandards() {

        syncService.syncAllStandards();

        return "All standards synced to vector database";
    }
}