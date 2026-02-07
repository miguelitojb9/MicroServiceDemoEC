package com.productService.exception;

import lombok.Getter;

@Getter
public class ValidationException extends RuntimeException {

    private final String fieldName;
    private final Object rejectedValue;
    private final String resourceName;
    private final String identifier;

    public ValidationException(String message) {
        super(message);
        this.fieldName = null;
        this.rejectedValue = null;
        this.resourceName = null;
        this.identifier = null;
    }

    public ValidationException(String message, String fieldName, Object rejectedValue) {
        super(message);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
        this.resourceName = null;
        this.identifier = null;
    }

    public ValidationException(String resourceName, String fieldName, Object fieldValue, String message) {
        super(String.format("%s no encontrado con %s: '%s'. %s",
                resourceName, fieldName, fieldValue, message));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.rejectedValue = fieldValue;
        this.identifier = String.valueOf(fieldValue);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.fieldName = null;
        this.rejectedValue = null;
        this.resourceName = null;
        this.identifier = null;
    }
}