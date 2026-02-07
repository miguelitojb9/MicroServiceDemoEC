package com.userService.fallback;

import com.userService.client.ProductoFeignClient;
import com.userService.dto.ProductResponse;
import com.userService.dto.ProductoDTO;
import com.userService.dto.ProductosRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class ProductoFeignClientFallback implements ProductoFeignClient {

    private static final Logger log = LoggerFactory.getLogger(ProductoFeignClientFallback.class);


    @Override
    public ResponseEntity<Page<ProductResponse>> obtenerProductosPorUsuario(String userId, int page, int size) {
        log.warn("Fallback activado para obtener productos del usuario: {}", userId);
        // Retornar página vacía en lugar de null
        Page<ProductResponse> emptyPage = new PageImpl<>(Collections.emptyList());
        return ResponseEntity.ok(emptyPage);
    }

    @Override
    public ResponseEntity<List<ProductResponse>> obtenerProductosBatch(List<String> productoIds) {
        log.warn("Fallback activado para productos batch (List<String>)");
        return ResponseEntity.ok(Collections.emptyList());
    }

    // Método adicional para crear productos de ejemplo si es necesario
    private List<ProductResponse> createFallbackProducts() {
        List<ProductResponse> fallbackProducts = new ArrayList<>();

        // Crear algunos productos de ejemplo para fallback
        ProductResponse product1 = new ProductResponse();
        product1.setId("fallback-1");
        product1.setName("Producto de Ejemplo");
        product1.setDescription("Información temporalmente no disponible");

        fallbackProducts.add(product1);

        return fallbackProducts;
    }
}