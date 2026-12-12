package com.example.standards.repository;

import com.example.standards.entity.StandardRelationship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StandardRelationshipRepository
        extends JpaRepository<StandardRelationship, Long> {

    List<StandardRelationship> findBySourceIsNumber(
            String sourceIsNumber);

    List<StandardRelationship> findByTargetIsNumber(
            String targetIsNumber);

    List<StandardRelationship> findBySourceIsNumberAndRelationshipType(
            String sourceIsNumber,
            String relationshipType);

    List<StandardRelationship> findByEvidenceStatus(
            String evidenceStatus);


    boolean existsBySourceIsNumberAndTargetIsNumberAndRelationshipType(
            String sourceIsNumber,
            String targetIsNumber,
            String relationshipType);
}
