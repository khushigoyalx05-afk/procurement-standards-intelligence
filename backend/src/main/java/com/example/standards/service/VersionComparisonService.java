package com.example.standards.service;

import com.example.standards.entity.Standard;
import org.springframework.stereotype.Service;

@Service
public class VersionComparisonService {

    public String determineVersionStatus(Standard standard) {

        if (standard.getStatus() == null) {
            return "NOT_VERIFIED";
        }

        if ("CURRENT".equalsIgnoreCase(standard.getStatus())) {
            return "CURRENT";
        }

        if ("NOT_VERIFIED".equalsIgnoreCase(standard.getStatus())) {
            return "NOT_VERIFIED";
        }

        return "NOT_VERIFIED";
    }
}