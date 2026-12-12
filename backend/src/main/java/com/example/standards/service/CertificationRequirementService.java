package com.example.standards.service;

import com.example.standards.entity.CertificationRequirement;
import com.example.standards.repository.CertificationRequirementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertificationRequirementService {

    private final CertificationRequirementRepository repository;

    public CertificationRequirementService(
            CertificationRequirementRepository repository) {
        this.repository = repository;
    }

    public CertificationRequirement create(
            CertificationRequirement requirement) {

        return repository.save(requirement);
    }

    public List<CertificationRequirement> getAll() {
        return repository.findAll();
    }

    public CertificationRequirement getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Certification requirement not found"));
    }

    public List<CertificationRequirement> getByIsNumber(
            String isNumber) {

        return repository.findByIsNumber(isNumber);
    }

    public CertificationRequirement update(
            Long id,
            CertificationRequirement updated) {

        CertificationRequirement existing =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Certification requirement not found"));

        existing.setIsNumber(updated.getIsNumber());
        existing.setCertificationType(
                updated.getCertificationType());
        existing.setRequirementStatus(
                updated.getRequirementStatus());
        existing.setRequirementDescription(
                updated.getRequirementDescription());
        existing.setSource(updated.getSource());
        existing.setSourceUrl(updated.getSourceUrl());

        return repository.save(existing);
    }

    public void delete(Long id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException(
                    "Certification requirement not found");
        }

        repository.deleteById(id);
    }
}