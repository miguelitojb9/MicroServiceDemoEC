package com.userService.client;

import com.userService.config.FeignConfig;
import com.userService.dto.ProductResponse;
import com.userService.dto.ProductoDTO;
import com.userService.dto.ProductosRequest;
import com.userService.fallback.ProductoFeignClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(
        name = "producto-service",
        url = "${producto.service.url}",
        fallback = ProductoFeignClientFallback.class
)
public interface ProductoFeignClient {

    // Actualizar la ruta para que coincida con el endpoint correcto
    @GetMapping("/usuario/{userId}")
    ResponseEntity<Page<ProductResponse>> obtenerProductosPorUsuario(
            @PathVariable("userId") String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size);

    // Si necesitas un endpoint específico para múltiples productos
    @PostMapping("/batch")
    ResponseEntity<List<ProductResponse>> obtenerProductosBatch(
            @RequestBody List<String> productoIds);
}