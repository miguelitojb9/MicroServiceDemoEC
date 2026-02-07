package com.productService.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final String identifier;

    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.identifier = null;
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s no encontrado con %s: '%s'",
                resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.identifier = String.valueOf(fieldValue);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.resourceName = null;
        this.identifier = null;
    }
}