package com.example.standards.service;

import com.example.standards.dto.HybridSearchResult;
import com.example.standards.entity.Standard;
import com.example.standards.repository.StandardRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HybridSearchServiceTest {

    @Test
    void shouldReturnHighestScoringStandardFirst() {

        StandardRepository repository = mock(StandardRepository.class);
        VectorStoreService vectorStore = mock(VectorStoreService.class);
        LanguageProcessingService languageService =
                mock(LanguageProcessingService.class);

        HybridSearchService service =
                new HybridSearchService(
                        repository,
                        vectorStore,
                        languageService
                );

        Standard standard1 = mock(Standard.class);
        Standard standard2 = mock(Standard.class);

        when(standard1.getId()).thenReturn(1L);
        when(standard1.getTitle())
                .thenReturn("LED Street Lighting Luminaire");
        when(standard1.getScope())
                .thenReturn("LED street lighting luminaires");
        when(standard1.getSector())
                .thenReturn("Electrical");

        when(standard2.getId()).thenReturn(2L);
        when(standard2.getTitle())
                .thenReturn("General Purpose Luminaires");
        when(standard2.getScope())
                .thenReturn("General lighting requirements");
        when(standard2.getSector())
                .thenReturn("Electrical");

        when(languageService.normalizeQuery(
                "LED street lighting luminaire"))
                .thenReturn("LED street lighting luminaire");

        when(repository.searchStandards(
                "LED street lighting luminaire"))
                .thenReturn(List.of(standard1, standard2));

        when(repository.findById(1L))
                .thenReturn(Optional.of(standard1));

        when(repository.findById(2L))
                .thenReturn(Optional.of(standard2));

        Document vectorDocument =
                new Document(
                        "LED street lighting luminaire",
                        java.util.Map.of(
                                "databaseId", "1",
                                "distance", 0.1
                        )
                );

        when(vectorStore.search(
                "LED street lighting luminaire"))
                .thenReturn(List.of(vectorDocument));

        List<HybridSearchResult> results =
                service.search("LED street lighting luminaire");

        assertNotNull(results);
        assertFalse(results.isEmpty());

        assertEquals(
                "LED Street Lighting Luminaire",
                results.get(0).getStandard().getTitle()
        );

        assertEquals(
                0.54,
                results.get(0).getHybridScore(),
                0.0001
        );
    }
}