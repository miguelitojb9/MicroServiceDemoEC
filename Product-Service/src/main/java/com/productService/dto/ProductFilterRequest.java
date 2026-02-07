package com.productService.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para filtrar productos")
public class ProductFilterRequest {

    @Schema(description = "Término de búsqueda", example = "laptop")
    private String searchTerm;

    @Schema(description = "Categoría", example = "Electrónica")
    private String category;

    @Schema(description = "Subcategoría", example = "Laptops")
    private String subCategory;

    @Schema(description = "Marca", example = "Dell")
    private String brand;

    @Schema(description = "Precio mínimo", example = "100")
    private BigDecimal minPrice;

    @Schema(description = "Precio máximo", example = "2000")
    private BigDecimal maxPrice;

    @Schema(description = "Solo productos en stock", example = "true")
    private Boolean inStock;

    @Schema(description = "Solo productos destacados", example = "true")
    private Boolean featured;

    @Schema(description = "Solo productos activos", example = "true")
    private Boolean active;

    @Schema(description = "ID del usuario vendedor")
    private String userId;

    @Schema(description = "Rating mínimo", example = "4.0")
    private BigDecimal minRating;

    @Schema(description = "Lista de estados de producto")
    private List<String> statuses;

    @Schema(description = "Número de página", example = "0")
    @Builder.Default
    private Integer page = 0;

    @Schema(description = "Tamaño de página", example = "20")
    @Builder.Default
    private Integer size = 20;

    @Schema(description = "Campo para ordenar", example = "price")
    private String sortBy;

    @Schema(description = "Dirección del orden", example = "ASC")
    @Builder.Default
    private String sortDirection = "ASC";
}