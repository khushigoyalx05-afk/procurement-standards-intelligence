package com.example.standards.repository;

import com.example.standards.entity.CertificationRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CertificationRequirementRepository
        extends JpaRepository<CertificationRequirement, Long> {

    List<CertificationRequirement> findByIsNumber(String isNumber);

}