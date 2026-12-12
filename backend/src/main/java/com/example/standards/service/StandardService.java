package com.example.standards.service;


import com.example.standards.entity.Standard;
import com.example.standards.repository.StandardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StandardService {

    private final StandardRepository standardRepository;


    public StandardService(StandardRepository standardRepository) {
        this.standardRepository = standardRepository;
    }

    public Standard createStandard(Standard standard) {

        return standardRepository.save(standard);
    }

    public List<Standard> getAllStandards() {
        return standardRepository.findAll();
    }

    public Standard getStandardById(Long id) {
        return standardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Standard not found"));
    }

    public List<Standard> searchByTitle(String title) {
        return standardRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Standard> searchStandards(String query) {
        return standardRepository.searchStandards(query);
    }
    public Standard updateStandard(Long id, Standard updatedStandard) {

        Standard standard = standardRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Standard not found with id: " + id));

        standard.setIsNumber(updatedStandard.getIsNumber());
        standard.setTitle(updatedStandard.getTitle());
        standard.setScope(updatedStandard.getScope());
        standard.setEdition(updatedStandard.getEdition());
        standard.setRevision(updatedStandard.getRevision());
        standard.setStatus(updatedStandard.getStatus());
        standard.setSector(updatedStandard.getSector());
        standard.setSource(updatedStandard.getSource());
        standard.setSourceUrl(updatedStandard.getSourceUrl());

        return standardRepository.save(standard);
    }
    public Standard updateAmendment(
            Long id,
            Boolean hasAmendments,
            String latestAmendment) {

        Standard standard = standardRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Standard not found with id: " + id));

        standard.setHasAmendments(hasAmendments);
        standard.setLatestAmendment(latestAmendment);

        return standardRepository.save(standard);
    }
    public Standard updateRevision(
            Long id,
            String revision) {

        Standard standard = standardRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Standard not found with id: " + id));

        standard.setRevision(revision);

        return standardRepository.save(standard);
    }
    public void deleteStandard(Long id) {
        if (!standardRepository.existsById(id)) {
            throw new RuntimeException(
                    "Standard not found with id: " + id);
        }

        standardRepository.deleteById(id);
    }
}