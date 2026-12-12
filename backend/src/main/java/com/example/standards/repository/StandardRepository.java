package com.example.standards.repository;

import com.example.standards.entity.Standard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StandardRepository extends JpaRepository<Standard, Long> {

    List<Standard> findByTitleContainingIgnoreCase(String title);

    List<Standard> findBySectorIgnoreCase(String sector);

    @Query("""
        SELECT s FROM Standard s
        WHERE LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(s.scope) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(s.sector) LIKE LOWER(CONCAT('%', :query, '%'))
    """)
    List<Standard> searchStandards(@Param("query") String query);

    Optional<Standard> findByIsNumber(String isNumber);
}