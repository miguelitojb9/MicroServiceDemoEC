package com.userService.config;

import com.userService.exceptionHandler.ProductoNotFoundException;
import com.userService.exceptionHandler.ProductoServiceException;
import feign.RequestInterceptor;
import feign.Response;
import feign.codec.ErrorDecoder;
import jakarta.ws.rs.BadRequestException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            // Agregar headers comunes si es necesario
            requestTemplate.header("X-Service-Origin", "usuario-service");
            requestTemplate.header("Content-Type", "application/json");
        };
    }
}

