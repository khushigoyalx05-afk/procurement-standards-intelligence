package com.example.standards.controller;

import com.example.standards.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.standards.dto.RequirementExtractionResult;

@RestController
@CrossOrigin
@RequestMapping("/api/pdf")
public class PdfIngestionController {

    private final PdfIngestionService pdfIngestionService;
    private final PdfSearchService pdfSearchService;
    private final RequirementExtractionService requirementExtractionService;
    private final ProcurementRecommendationService procurementRecommendationService;


    public PdfIngestionController(
            PdfIngestionService pdfIngestionService,
            PdfSearchService pdfSearchService,
            RequirementExtractionService requirementExtractionService,
            ProcurementRecommendationService procurementRecommendationService
            ) {

        this.pdfIngestionService = pdfIngestionService;
        this.pdfSearchService = pdfSearchService;
        this.requirementExtractionService = requirementExtractionService;
        this.procurementRecommendationService =
                procurementRecommendationService;
    }
    @PostMapping("/upload")
    public ResponseEntity<String> uploadPdf(
            @RequestParam("file") MultipartFile file) {

        try {

            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Please upload a PDF file");
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest()
                        .body("Only PDF files are supported");
            }

            int chunks = pdfIngestionService.ingestPdf(file);

            return ResponseEntity.ok(
                    "PDF uploaded successfully. " +
                            chunks + " chunks added to Qdrant."
            );

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body("PDF processing failed: " + e.getMessage());
        }
    }
    @GetMapping("/search")
    public ResponseEntity<?> searchPdf(
            @RequestParam String query) {

        try {

            return ResponseEntity.ok(
                    pdfSearchService.search(query)
            );

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body("Search failed: " + e.getMessage());
        }
    }
    @PostMapping("/extract-requirements")
    public ResponseEntity<?> extractRequirements(
            @RequestParam String query) {

        try {
            String documentText =
                    pdfSearchService.getDocumentText(query);

            if (documentText.isBlank()) {
                return ResponseEntity.badRequest()
                        .body("No procurement document found");
            }

            RequirementExtractionResult requirements =
                    requirementExtractionService
                            .extractRequirements(documentText);

            return ResponseEntity.ok(requirements);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Requirement extraction failed: "
                            + e.getMessage());
        }
    }


    @PostMapping("/recommend")
    public ResponseEntity<?> recommendFromPdf(
            @RequestParam String query) {

        try {

            String documentText =
                    pdfSearchService.getDocumentText(query);

            if (documentText.isBlank()) {
                return ResponseEntity.badRequest()
                        .body("No procurement document found");
            }

            return ResponseEntity.ok(
                    procurementRecommendationService
                            .recommend(documentText)
            );

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body("Recommendation failed: "
                            + e.getMessage());
        }
    }
}