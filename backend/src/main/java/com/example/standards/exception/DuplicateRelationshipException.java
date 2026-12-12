package com.example.standards.exception;
public class DuplicateRelationshipException extends RuntimeException {

    public DuplicateRelationshipException(String message) {
        super(message);
    }
}