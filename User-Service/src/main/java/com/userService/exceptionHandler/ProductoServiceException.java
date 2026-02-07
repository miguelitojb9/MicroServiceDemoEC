package com.userService.exceptionHandler;
public class ProductoServiceException extends RuntimeException {
    public ProductoServiceException(String message) {
        super(message);
    }

    public ProductoServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}