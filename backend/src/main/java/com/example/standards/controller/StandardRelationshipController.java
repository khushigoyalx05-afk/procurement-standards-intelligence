package com.example.standards.controller;

import com.example.standards.entity.StandardRelationship;
import com.example.standards.service.StandardRelationshipService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/relationships")
public class StandardRelationshipController {

    private final StandardRelationshipService service;


    public StandardRelationshipController(
            StandardRelationshipService service) {
        this.service = service;
    }

    @PostMapping
    public StandardRelationship create(
            @RequestBody StandardRelationship relationship) {

        return service.create(relationship);
    }

    @GetMapping
    public List<StandardRelationship> getAll() {

        return service.getAll();
    }

    @GetMapping("/{id}")
    public StandardRelationship getById(
            @PathVariable Long id) {

        return service.getById(id);
    }

    @GetMapping("/source")
    public List<StandardRelationship> getBySource(
            @RequestParam String isNumber) {

        return service.getBySource(isNumber);
    }

    @GetMapping("/target")
    public List<StandardRelationship> getByTarget(
            @RequestParam String isNumber) {

        return service.getByTarget(isNumber);
    }

    @GetMapping("/type")
    public List<StandardRelationship> getByType(
            @RequestParam String isNumber,
            @RequestParam String relationshipType) {

        return service.getByType(
                isNumber,
                relationshipType
        );
    }

    @PutMapping("/{id}")
    public StandardRelationship update(
            @PathVariable Long id,
            @RequestBody StandardRelationship relationship) {

        return service.update(id, relationship);
    }

    @DeleteMapping("/{id}")
    public String delete(
            @PathVariable Long id) {

        service.delete(id);

        return "Standard relationship deleted successfully";
    }
}