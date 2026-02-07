package com.userService.service;

import com.userService.client.ProductoFeignClient;
import com.userService.dto.ProductResponse;
import com.userService.dto.ProductoDTO;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductoIntegrationService {

    private final ProductoFeignClient productoFeignClient;

    public List<ProductResponse> obtenerProductosDelUsuario(String usuarioId) {
        try {
            ResponseEntity<Page<ProductResponse>> response =
                    productoFeignClient.obtenerProductosPorUsuario(usuarioId, 0, 50);
            return response.getBody().getContent();
        } catch (Exception e) {
            log.error("Error obteniendo productos para usuario {}", usuarioId, e);
            return Collections.emptyList();
        }
    }

//    public List<ProductResponse> obtenerProductosFavoritos(List<String> productoIds) {
//        if (productoIds == null || productoIds.isEmpty()) {
//            return Collections.emptyList();
//        }
//
//        try {
//            ResponseEntity<List<ProductResponse>> response =
//                    productoFeignClient.obtenerProductosPorIds(productoIds, 0, 50);
//            return response.getBody();
//        } catch (Exception e) {
//            log.error("Error obteniendo productos por IDs", e);
//            return Collections.emptyList();
//        }
//    }
}