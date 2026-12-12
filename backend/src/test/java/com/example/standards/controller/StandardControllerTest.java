package com.example.standards.controller;

import com.example.standards.dto.Recommendation;
import com.example.standards.dto.StandardRequirementEvidence;
import com.example.standards.entity.Standard;
import com.example.standards.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StandardController.class)
class StandardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StandardService standardService;

    @MockitoBean
    private RagService ragService;

    @MockitoBean
    private ProcurementRecommendationService procurementRecommendationService;

    @MockitoBean
    private StandardRelationshipSyncService standardRelationshipSyncService;

    @MockitoBean
    private PdfTextExtractionService pdfTextExtractionService;

    @MockitoBean
    private StandardVectorSyncService standardVectorSyncService;

    @MockitoBean
    private Neo4jService neo4jService;


    @Test
    void shouldCreateStandard() throws Exception {

        Standard standard = mock(Standard.class);

        when(standardService.createStandard(any(Standard.class)))
                .thenReturn(standard);

        when(standard.getIsNumber())
                .thenReturn("IS 10322:2026");

        when(standard.getTitle())
                .thenReturn("Luminaires");

        mockMvc.perform(
                        post("/api/standards")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "isNumber": "IS 10322:2026",
                                    "title": "Luminaires",
                                    "scope": "Requirements for luminaires",
                                    "edition": "2026",
                                    "status": "CURRENT",
                                     "sector": "Electrical"
                                }
                                """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isNumber")
                        .value("IS 10322:2026"))
                .andExpect(jsonPath("$.title")
                        .value("Luminaires"));

        verify(standardService)
                .createStandard(any(Standard.class));

        verify(standardVectorSyncService)
                .syncStandard(standard);
    }
    @Test
    void shouldRejectInvalidStandard() throws Exception {

        mockMvc.perform(
                        post("/api/standards")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "isNumber": "",
                                "title": "",
                                "scope": "Requirements for luminaires",
                                "edition": "2026",
                                "status": "CURRENT",
                                "sector": ""
                            }
                            """)
                )
                .andExpect(status().isBadRequest());

        verify(standardService, never())
                .createStandard(any(Standard.class));
    }

    @Test
    void shouldReturnRecommendations() throws Exception {

        Recommendation recommendation = mock(Recommendation.class);

        when(ragService.generateRecommendations(
                "LED street lighting luminaires"))
                .thenReturn(List.of(recommendation));

        mockMvc.perform(
                        get("/api/standards/recommend")
                                .param(
                                        "query",
                                        "LED street lighting luminaires"
                                )
                )
                .andExpect(status().isOk());

        verify(ragService)
                .generateRecommendations(
                        "LED street lighting luminaires"
                );
    }


    @Test
    void shouldReturnProcurementRecommendations() throws Exception {

        StandardRequirementEvidence evidence =
                mock(StandardRequirementEvidence.class);

        when(procurementRecommendationService.recommend(
                "LED street lighting luminaires"))
                .thenReturn(List.of(evidence));

        mockMvc.perform(
                        get("/api/standards/procurement-recommend")
                                .param(
                                        "documentText",
                                        "LED street lighting luminaires"
                                )
                )
                .andExpect(status().isOk());

        verify(procurementRecommendationService)
                .recommend(
                        "LED street lighting luminaires"
                );
    }


    @Test
    void shouldReturnAllStandards() throws Exception {

        Standard standard = mock(Standard.class);

        when(standardService.getAllStandards())
                .thenReturn(List.of(standard));

        mockMvc.perform(
                        get("/api/standards")
                )
                .andExpect(status().isOk());

        verify(standardService)
                .getAllStandards();
    }


    @Test
    void shouldDeleteStandard() throws Exception {

        doNothing()
                .when(standardService)
                .deleteStandard(5L);

        mockMvc.perform(
                        delete("/api/standards/5")
                )
                .andExpect(status().isOk())
                .andExpect(
                        content().string(
                                "Standard deleted successfully"
                        )
                );

        verify(standardService)
                .deleteStandard(5L);
    }
    @Test
    void shouldExtractPdfText() throws Exception {

        when(pdfTextExtractionService.extractText(any()))
                .thenReturn("LED street lighting luminaire");

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.pdf",
                        "application/pdf",
                        "dummy pdf content".getBytes()
                );

        mockMvc.perform(
                        multipart("/api/standards/extract-pdf")
                                .file(file)
                )
                .andExpect(status().isOk())
                .andExpect(
                        content().string(
                                "LED street lighting luminaire"
                        )
                );

        verify(pdfTextExtractionService)
                .extractText(any());
    }
    @Test
    void shouldReturnProcurementRecommendationsFromPdf() throws Exception {

        StandardRequirementEvidence evidence =
                mock(StandardRequirementEvidence.class);

        when(pdfTextExtractionService.extractText(any()))
                .thenReturn("LED street lighting luminaire");

        when(procurementRecommendationService.recommend(
                "LED street lighting luminaire"))
                .thenReturn(List.of(evidence));

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "procurement.pdf",
                        "application/pdf",
                        "dummy pdf content".getBytes()
                );

        mockMvc.perform(
                        multipart("/api/standards/procurement-recommend-pdf")
                                .file(file)
                )
                .andExpect(status().isOk());

        verify(pdfTextExtractionService)
                .extractText(any());

        verify(procurementRecommendationService)
                .recommend(
                        "LED street lighting luminaire"
                );
    }
    @Test
    void shouldReturnBadRequestForInvalidPdf() throws Exception {

        when(pdfTextExtractionService.extractText(any()))
                .thenThrow(
                        new IllegalArgumentException(
                                "Invalid PDF file"
                        )
                );

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.txt",
                        "text/plain",
                        "not a pdf".getBytes()
                );

        mockMvc.perform(
                        multipart("/api/standards/extract-pdf")
                                .file(file)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        content().string("Invalid PDF file")
                );

        verify(pdfTextExtractionService)
                .extractText(any());
    }
}