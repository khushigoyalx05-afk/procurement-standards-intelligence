package com.example.standards.service;

import com.example.standards.entity.StandardRelationship;
import com.example.standards.exception.DuplicateRelationshipException;
import com.example.standards.repository.StandardRelationshipRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StandardRelationshipService {

    private final StandardRelationshipRepository repository;
    private final Neo4jService neo4jService;


    public StandardRelationshipService(
            StandardRelationshipRepository repository,
            Neo4jService neo4jService) {

        this.repository = repository;
        this.neo4jService = neo4jService;
    }


    public StandardRelationship create(
            StandardRelationship relationship) {

        boolean exists =
                repository.existsBySourceIsNumberAndTargetIsNumberAndRelationshipType(
                        relationship.getSourceIsNumber(),
                        relationship.getTargetIsNumber(),
                        relationship.getRelationshipType()
                );

        if (exists) {
            throw new DuplicateRelationshipException(
                    "This standard relationship already exists"
            );
        }

        StandardRelationship saved =
                repository.save(relationship);

        neo4jService.syncRelationship(saved);

        return saved;
    }

    public List<StandardRelationship> getAll() {
        return repository.findAll();
    }

    public StandardRelationship getById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Standard relationship not found"));
    }

    public List<StandardRelationship> getBySource(
            String sourceIsNumber) {

        return repository.findBySourceIsNumber(sourceIsNumber);
    }

    public List<StandardRelationship> getByTarget(
            String targetIsNumber) {

        return repository.findByTargetIsNumber(targetIsNumber);
    }

    public List<StandardRelationship> getByType(
            String sourceIsNumber,
            String relationshipType) {

        return repository
                .findBySourceIsNumberAndRelationshipType(
                        sourceIsNumber,
                        relationshipType
                );
    }

    public StandardRelationship update(
            Long id,
            StandardRelationship updated) {

        StandardRelationship existing =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Standard relationship not found"));

        existing.setSourceIsNumber(
                updated.getSourceIsNumber());

        existing.setTargetIsNumber(
                updated.getTargetIsNumber());

        existing.setRelationshipType(
                updated.getRelationshipType());

        existing.setDescription(
                updated.getDescription());

        existing.setSource(
                updated.getSource());

        existing.setSourceUrl(
                updated.getSourceUrl());

        existing.setEvidenceStatus(
                updated.getEvidenceStatus());

        StandardRelationship saved =
                repository.save(existing);

        neo4jService.updateRelationship(
                saved.getSourceIsNumber(),
                saved.getTargetIsNumber(),
                saved.getRelationshipType(),
                saved.getEvidenceStatus(),
                saved.getDescription(),
                saved.getSource(),
                saved.getSourceUrl()
        );

        return saved;
    }

    public void delete(Long id) {

        StandardRelationship existing =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Standard relationship not found"));
        neo4jService.deleteRelationship(
                existing.getSourceIsNumber(),
                existing.getTargetIsNumber(),
                existing.getRelationshipType()
        );


        repository.deleteById(id);
    }
}