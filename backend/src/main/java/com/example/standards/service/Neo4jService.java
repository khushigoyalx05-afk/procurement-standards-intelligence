package com.example.standards.service;

import com.example.standards.entity.Standard;
import com.example.standards.entity.StandardRelationship;
import com.example.standards.repository.StandardRepository;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

@Service
public class Neo4jService {

    private final Neo4jClient neo4jClient;
    private final StandardRepository standardRepository;

    public Neo4jService(
            Neo4jClient neo4jClient,
            StandardRepository standardRepository) {

        this.neo4jClient = neo4jClient;
        this.standardRepository = standardRepository;
    }

    public void syncRelationship(StandardRelationship relationship) {

        Standard sourceStandard = standardRepository
                .findByIsNumber(relationship.getSourceIsNumber())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Source standard not found: "
                                        + relationship.getSourceIsNumber()));

        Standard targetStandard = standardRepository
                .findByIsNumber(relationship.getTargetIsNumber())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Target standard not found: "
                                        + relationship.getTargetIsNumber()));

        String query = """
            MERGE (source:Standard {
                isNumber: $sourceIsNumber
            })
            SET source.title = $sourceTitle,
                source.edition = $sourceEdition,
                source.status = $sourceStatus

            MERGE (target:Standard {
                isNumber: $targetIsNumber
            })
            SET target.title = $targetTitle,
                target.edition = $targetEdition,
                target.status = $targetStatus

            MERGE (source)-[r:STANDARD_RELATIONSHIP {
                relationshipType: $relationshipType
            }]->(target)

            SET r.evidenceStatus = $evidenceStatus,
                r.description = $description,
                r.source = $source,
                r.sourceUrl = $sourceUrl
            """;

        neo4jClient.query(query)

                .bind(sourceStandard.getIsNumber())
                .to("sourceIsNumber")

                .bind(sourceStandard.getTitle())
                .to("sourceTitle")

                .bind(sourceStandard.getEdition())
                .to("sourceEdition")

                .bind(sourceStandard.getStatus())
                .to("sourceStatus")

                .bind(targetStandard.getIsNumber())
                .to("targetIsNumber")

                .bind(targetStandard.getTitle())
                .to("targetTitle")

                .bind(targetStandard.getEdition())
                .to("targetEdition")

                .bind(targetStandard.getStatus())
                .to("targetStatus")

                .bind(relationship.getRelationshipType())
                .to("relationshipType")

                .bind(relationship.getEvidenceStatus())
                .to("evidenceStatus")

                .bind(relationship.getDescription())
                .to("description")

                .bind(relationship.getSource())
                .to("source")

                .bind(relationship.getSourceUrl())
                .to("sourceUrl")

                .run();
    }

    public Collection<Map<String, Object>> getRelatedStandards(
            String isNumber) {

        String query = """
            MATCH path =
                (s:Standard {isNumber: $isNumber})
                -[rels*1..2]-
                (related:Standard)
            WHERE related <> s
              AND ALL(r IN rels WHERE r.evidenceStatus = 'VERIFIED')
            RETURN
                related.isNumber AS isNumber,
                related.title AS title,
                related.edition AS edition,
                related.status AS status,
                length(path) AS hopDistance,
                [r IN rels | coalesce(r.relationshipType, type(r))] AS relationships,
                [r IN rels | r.evidenceStatus] AS evidenceStatuses,
                [r IN rels | r.description] AS descriptions,
                [r IN rels | r.source] AS sources,
                [r IN rels | r.sourceUrl] AS sourceUrls
            """;

        return neo4jClient.query(query)
                .bind(isNumber)
                .to("isNumber")
                .fetch()
                .all();
    }

    public Collection<Map<String, Object>> getAllVerifiedRelationships() {

        String query = """
        MATCH (source:Standard)
              -[r:STANDARD_RELATIONSHIP]->
              (target:Standard)

        WHERE r.evidenceStatus = 'VERIFIED'

        RETURN
            source.isNumber AS sourceIsNumber,
            source.title AS sourceTitle,
            source.edition AS sourceEdition,
            source.status AS sourceStatus,

            r.relationshipType AS relationshipType,
            r.evidenceStatus AS evidenceStatus,
            r.description AS description,
            r.source AS source,
            r.sourceUrl AS sourceUrl,

            target.isNumber AS targetIsNumber,
            target.title AS targetTitle,
            target.edition AS targetEdition,
            target.status AS targetStatus

        ORDER BY source.isNumber, target.isNumber
        """;

        return neo4jClient.query(query)
                .fetch()
                .all();
    }

    public void updateRelationship(
            String sourceIsNumber,
            String targetIsNumber,
            String relationshipType,
            String evidenceStatus,
            String description,
            String source,
            String sourceUrl) {

        Standard sourceStandard = standardRepository
                .findByIsNumber(sourceIsNumber)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Source standard not found: " + sourceIsNumber));

        Standard targetStandard = standardRepository
                .findByIsNumber(targetIsNumber)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Target standard not found: " + targetIsNumber));

        String query = """
        MERGE (source:Standard {
            isNumber: $sourceIsNumber
        })
        SET source.title = $sourceTitle,
            source.edition = $sourceEdition,
            source.status = $sourceStatus

        MERGE (target:Standard {
            isNumber: $targetIsNumber
        })
        SET target.title = $targetTitle,
            target.edition = $targetEdition,
            target.status = $targetStatus

        MERGE (source)-[r:STANDARD_RELATIONSHIP {
            relationshipType: $relationshipType
        }]->(target)

        SET r.evidenceStatus = $evidenceStatus,
            r.description = $description,
            r.source = $source,
            r.sourceUrl = $sourceUrl
        """;

        neo4jClient.query(query)
                .bind(sourceStandard.getIsNumber())
                .to("sourceIsNumber")

                .bind(sourceStandard.getTitle())
                .to("sourceTitle")

                .bind(sourceStandard.getEdition())
                .to("sourceEdition")

                .bind(sourceStandard.getStatus())
                .to("sourceStatus")

                .bind(targetStandard.getIsNumber())
                .to("targetIsNumber")

                .bind(targetStandard.getTitle())
                .to("targetTitle")

                .bind(targetStandard.getEdition())
                .to("targetEdition")

                .bind(targetStandard.getStatus())
                .to("targetStatus")

                .bind(relationshipType)
                .to("relationshipType")

                .bind(evidenceStatus)
                .to("evidenceStatus")

                .bind(description)
                .to("description")

                .bind(source)
                .to("source")

                .bind(sourceUrl)
                .to("sourceUrl")

                .run();
    }

    public void deleteRelationship(
            String sourceIsNumber,
            String targetIsNumber,
            String relationshipType) {

        String query = """
            MATCH (source:Standard {isNumber: $sourceIsNumber})
                  -[r:STANDARD_RELATIONSHIP {
                      relationshipType: $relationshipType
                  }]->
                  (target:Standard {isNumber: $targetIsNumber})

            DELETE r
            """;

        neo4jClient.query(query)
                .bind(sourceIsNumber).to("sourceIsNumber")
                .bind(targetIsNumber).to("targetIsNumber")
                .bind(relationshipType).to("relationshipType")
                .run();
    }
}