package com.productService.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/cache")
@RequiredArgsConstructor
@Tag(name = "Cache Management", description = "APIs para gestionar la cache")
public class ProductCacheController {

    private final CacheManager cacheManager;

    @DeleteMapping("/clear")
    @Operation(summary = "Limpiar toda la cache",
            description = "Elimina todos los datos de cache del sistema")
    public ResponseEntity<Void> clearAllCache() {
        cacheManager.getCacheNames()
                .forEach(cacheName -> Objects.requireNonNull(cacheManager.getCache(cacheName)).clear());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear/{cacheName}")
    @Operation(summary = "Limpiar cache específica",
            description = "Elimina los datos de una cache específica")
    public ResponseEntity<Void> clearCache(@PathVariable String cacheName) {
        Objects.requireNonNull(cacheManager.getCache(cacheName)).clear();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/names")
    @Operation(summary = "Obtener nombres de cache",
            description = "Retorna los nombres de todas las caches configuradas")
    public ResponseEntity<String[]> getCacheNames() {
        return ResponseEntity.ok(cacheManager.getCacheNames().toArray(new String[0]));
    }
}