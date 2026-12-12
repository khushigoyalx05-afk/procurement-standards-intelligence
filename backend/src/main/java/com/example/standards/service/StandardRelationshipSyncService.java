package com.example.standards.service;

import com.example.standards.entity.StandardRelationship;
import com.example.standards.repository.StandardRelationshipRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StandardRelationshipSyncService {

    private final StandardRelationshipRepository
            standardRelationshipRepository;

    private final Neo4jService neo4jService;

    public StandardRelationshipSyncService(
            StandardRelationshipRepository standardRelationshipRepository,
            Neo4jService neo4jService) {

        this.standardRelationshipRepository =
                standardRelationshipRepository;

        this.neo4jService = neo4jService;
    }

    public void syncVerifiedRelationships() {

        List<StandardRelationship> relationships =
                standardRelationshipRepository
                        .findByEvidenceStatus("VERIFIED");

        for (StandardRelationship relationship : relationships) {

            neo4jService.syncRelationship(relationship);
        }
    }
}