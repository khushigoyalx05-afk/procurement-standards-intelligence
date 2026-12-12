package com.example.standards.controller;

import com.example.standards.entity.CertificationRequirement;
import com.example.standards.service.CertificationRequirementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/certifications")
public class CertificationRequirementController {

    private final CertificationRequirementService service;

    public CertificationRequirementController(
            CertificationRequirementService service) {
        this.service = service;
    }

    @PostMapping
    public CertificationRequirement create(
            @RequestBody CertificationRequirement requirement) {

        return service.create(requirement);
    }

    @GetMapping
    public List<CertificationRequirement> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CertificationRequirement getById(
            @PathVariable Long id) {

        return service.getById(id);
    }

    @GetMapping("/standard")
    public List<CertificationRequirement> getByIsNumber(
            @RequestParam String isNumber) {

        return service.getByIsNumber(isNumber);
    }

    @PutMapping("/{id}")
    public CertificationRequirement update(
            @PathVariable Long id,
            @RequestBody CertificationRequirement requirement) {

        return service.update(id, requirement);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {

        service.delete(id);

        return "Certification requirement deleted";
    }
}