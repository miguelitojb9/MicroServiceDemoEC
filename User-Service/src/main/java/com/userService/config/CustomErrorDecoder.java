package com.userService.config;

import com.userService.exceptionHandler.ProductoNotFoundException;
import com.userService.exceptionHandler.ProductoServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;
import jakarta.ws.rs.BadRequestException;

// Decodificador de errores personalizado
public class CustomErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        switch (response.status()) {
            case 400:
                return new BadRequestException("Bad Request");
            case 404:
                return new ProductoNotFoundException("Producto no encontrado");
            case 500:
                return new ProductoServiceException("Error en servicio de productos");
            default:
                return new Exception("Error desconocido");
        }
    }
}