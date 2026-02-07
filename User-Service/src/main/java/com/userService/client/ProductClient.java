package com.userService.client;


import com.userService.config.FeignConfig;
import com.userService.dto.ProductResponse;
import com.userService.exceptionHandler.ProductClientFallback;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(
        name = "product-service",
        configuration = FeignConfig.class,
        fallback = ProductClientFallback.class
)
public interface ProductClient {

    @GetMapping("/api/v1/products/user/{userId}")
    @CircuitBreaker(name = "productService", fallbackMethod = "getUserProductsFallback")
    List<ProductResponse> getUserProducts(@PathVariable String userId);

    default List<ProductResponse> getUserProductsFallback(String userId, Throwable t) {
        return List.of();
    }
}