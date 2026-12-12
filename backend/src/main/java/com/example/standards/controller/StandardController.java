package com.example.standards.controller;


import com.example.standards.dto.ProcurementRecommendationRequest;
import com.example.standards.dto.Recommendation;
import com.example.standards.entity.Standard;
import com.example.standards.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;

import com.example.standards.dto.HybridSearchResult;

import com.example.standards.dto.StandardRequirementEvidence;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/standards")
public class StandardController {

    private final StandardService standardService;
    private final RagService ragService;
    private final ProcurementRecommendationService procurementRecommendationService;
    private final StandardRelationshipSyncService
            standardRelationshipSyncService;
    private final PdfTextExtractionService pdfTextExtractionService;
    private final StandardVectorSyncService standardVectorSyncService;
    private final Neo4jService neo4jService;
    public StandardController(
            StandardService standardService,
            RagService ragService,
            StandardRelationshipSyncService standardRelationshipSyncService,
            ProcurementRecommendationService procurementRecommendationService,
            PdfTextExtractionService pdfTextExtractionService,
            StandardVectorSyncService standardVectorSyncService,
            Neo4jService neo4jService ) {

        this.standardService =
                standardService;

        this.ragService =
                ragService;

        this.standardRelationshipSyncService =
                standardRelationshipSyncService;

        this.procurementRecommendationService =
                procurementRecommendationService;

        this.pdfTextExtractionService =
                pdfTextExtractionService;

        this.standardVectorSyncService =
                standardVectorSyncService;

        this.neo4jService =
                neo4jService;
    }
    @PostMapping
    public Standard createStandard(@Valid @RequestBody Standard standard) {

        Standard savedStandard =
                standardService.createStandard(standard);

        standardVectorSyncService.syncStandard(savedStandard);

        return savedStandard;
    }

    @PostMapping("/sync")
    public String syncStandards() {
        standardVectorSyncService.syncAllStandards();
        return "Standards synced successfully";
    }


    @PostMapping("/sync-relationships")
    public String syncRelationships() {

        standardRelationshipSyncService.syncVerifiedRelationships();

        return "Verified standard relationships synchronized to Neo4j";
    }

    @PostMapping(
            value = "/extract-pdf",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<String> extractPdf(
            @RequestParam("file") MultipartFile file) {

        try {

            String text =
                    pdfTextExtractionService
                            .extractText(file);

            return ResponseEntity.ok(text);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(
                            "Failed to extract PDF text: "
                                    + e.getMessage()
                    );
        }
    }
    @PostMapping(
            value = "/procurement-recommend-pdf",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<?> procurementRecommendPdf(
            @RequestParam("file") MultipartFile file) {

        try {

            String documentText =
                    pdfTextExtractionService
                            .extractText(file);

            List<StandardRequirementEvidence> recommendations =
                    procurementRecommendationService
                            .recommend(documentText);

            return ResponseEntity.ok(
                    recommendations
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(
                            "Failed to process procurement PDF: "
                                    + e.getMessage()
                    );
        }
    }
    @PostMapping("/procurement-recommend-text")
    public ResponseEntity<?> procurementRecommendText(
            @RequestBody String documentText) {

        try {

            if (documentText == null || documentText.isBlank()) {
                return ResponseEntity
                        .badRequest()
                        .body("Procurement specification text is required.");
            }

            List<StandardRequirementEvidence> recommendations =
                    procurementRecommendationService
                            .recommend(documentText);

            return ResponseEntity.ok(recommendations);

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(
                            "Failed to process procurement text: "
                                    + e.getMessage()
                    );
        }
    }

    @GetMapping
    public List<Standard> getAllStandards() {
        return standardService.getAllStandards();
    }

    @GetMapping("/{id}")
    public Standard getStandard(@PathVariable Long id) {
        return standardService.getStandardById(id);
    }

    @GetMapping("/search")
    public List<Standard> search(
            @RequestParam String title) {

        return standardService.searchByTitle(title);
    }

    @GetMapping("/recommend")
    public List<Recommendation> recommend(
            @RequestParam String query) {

        return ragService.generateRecommendations(query);
    }
    @GetMapping("/procurement-recommend")
    public List<StandardRequirementEvidence> procurementRecommend(
            @RequestParam String documentText) {

        return procurementRecommendationService
                .recommend(documentText);
    }

    @GetMapping("/relationships")
    public Collection<Map<String, Object>> getAllVerifiedRelationships() {
        return neo4jService.getAllVerifiedRelationships();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Standard> updateStandard(
            @PathVariable Long id,
            @Valid
            @RequestBody Standard updatedStandard) {

        Standard standard =
                standardService.updateStandard(id, updatedStandard);

        return ResponseEntity.ok(standard);
    }
    @PutMapping("/{id}/amendment")
    public ResponseEntity<Standard> updateAmendment(
            @PathVariable Long id,
            @RequestParam Boolean hasAmendments,
            @RequestParam(required = false) String latestAmendment) {

        Standard standard = standardService.updateAmendment(
                id,
                hasAmendments,
                latestAmendment
        );

        return ResponseEntity.ok(standard);
    }
    @PutMapping("/{id}/revision")
    public ResponseEntity<Standard> updateRevision(
            @PathVariable Long id,
            @RequestParam String revision) {

        Standard standard =
                standardService.updateRevision(id, revision);

        return ResponseEntity.ok(standard);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStandard(@PathVariable Long id) {
        standardService.deleteStandard(id);
        return ResponseEntity.ok("Standard deleted successfully");
    }

}