package com.productService.controller;

import com.productService.dto.*;
import com.productService.service.ProductAuditService;
import com.productService.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Validated
@Tag(name = "Productos", description = "Operaciones relacionadas con productos")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Obtener todos los productos", description = "Devuelve una lista de todos los productos disponibles")
    @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente")
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @Parameter(description = "Número de página para paginación", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) int page,

            @Parameter(description = "Tamaño de página para paginación", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,

            @Parameter(description = "Campo por el cual ordenar ", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Dirección de ordenamiento (asc o desc)", example = "desc")
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Page<ProductResponse> products = productService.getAllProducts(page, size, sortBy, sortDir);
        return ResponseEntity.ok(products);
    }


    @PostMapping("/search")
    @Operation(summary = "Buscar productos con filtros", description = "Permite buscar productos utilizando múltiples criterios de filtrado")
    @ApiResponse(responseCode = "200", description = "Productos encontrados exitosamente")
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            @Valid @RequestBody ProductFilterRequest filter) {
        Page<ProductResponse> products = productService.searchProducts(filter);
        return ResponseEntity.ok(products);
    }


    @GetMapping("/sku/{sku}")
    @Operation(summary = "Obtener producto por SKU",
            description = "Retorna un producto específico por su SKU")
    public ResponseEntity<ProductResponse> getProductBySku(@PathVariable String sku) {
        ProductResponse product = productService.getProductBySku(sku);
        return ResponseEntity.ok(product);
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo producto",
            description = "Crea un nuevo producto en el sistema")
    @ApiResponse(responseCode = "201", description = "Producto creado exitosamente")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest productRequest) {

        ProductResponse createdProduct = productService.createProduct(productRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }



    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductRequest productRequest) {

        ProductResponse updatedProduct = productService.updateProduct(id, productRequest);
        return ResponseEntity.ok(updatedProduct);
    }


    @PatchMapping("/{id}/stock")
    @Operation(summary = "Actualizar stock del producto",
            description = "Ajusta el stock de un producto (aumentar o disminuir)")
    public ResponseEntity<ProductResponse> updateStock(
            @PathVariable String id,
            @Valid @RequestBody ProductStockUpdateRequest stockRequest) {

        ProductResponse updatedProduct = productService.updateStock(id, stockRequest);
        return ResponseEntity.ok(updatedProduct);
    }

    @PostMapping("/bulk-update")
    @Operation(summary = "Actualización masiva de productos",
            description = "Actualiza múltiples productos simultáneamente")
    public ResponseEntity<List<ProductResponse>> bulkUpdate(
            @Valid @RequestBody ProductBulkUpdateRequest bulkRequest) {

        List<ProductResponse> updatedProducts = productService.bulkUpdate(bulkRequest);
        return ResponseEntity.ok(updatedProducts);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto",
            description = "Elimina (soft delete) un producto del sistema")
    @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Obtener productos por usuario",
            description = "Retorna los productos de un usuario específico")
    public ResponseEntity<Page<ProductResponse>> getProductsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ProductResponse> products = productService.getProductsByUser(userId, page, size);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/categories")
    @Operation(summary = "Obtener todas las categorías",
            description = "Retorna una lista de todas las categorías de productos activos")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = productService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/brands")
    @Operation(summary = "Obtener todas las marcas",
            description = "Retorna una lista de todas las marcas de productos activos")
    public ResponseEntity<List<String>> getAllBrands() {
        List<String> brands = productService.getAllBrands();
        return ResponseEntity.ok(brands);
    }

    @GetMapping("/stats")
    @Operation(summary = "Obtener estadísticas de productos",
            description = "Retorna estadísticas generales de los productos")
    public ResponseEntity<ProductStatsResponse> getProductStats() {
        ProductStatsResponse stats = productService.getProductStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/featured")
    @Operation(summary = "Obtener productos destacados",
            description = "Retorna una lista de productos marcados como destacados")
    public ResponseEntity<Page<ProductResponse>> getFeaturedProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // Implementar lógica para productos destacados
        return ResponseEntity.ok().build();
    }


    // Agregar este método adicional
    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Obtener productos por usuario (para servicio de usuarios)",
            description = "Retorna los productos de un usuario específico - Endpoint para integración")
    public ResponseEntity<List<ProductResponse>> getProductsByUserForIntegration(
            @PathVariable String usuarioId) {

        // Usar tamaño máximo para evitar paginación en integraciones
        Page<ProductResponse> products = productService.getProductsByUser(usuarioId, 0, 1000);
        return ResponseEntity.ok(products.getContent());
    }

    // O con paginación si la prefieres
    @GetMapping("/usuario/{usuarioId}/page")
    @Operation(summary = "Obtener productos por usuario con paginación")
    public ResponseEntity<Page<ProductResponse>> getProductsByUserWithPaging(
            @PathVariable String usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ProductResponse> products = productService.getProductsByUser(usuarioId, page, size);
        return ResponseEntity.ok(products);
    }
}
