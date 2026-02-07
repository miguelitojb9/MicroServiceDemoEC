package com.productService.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO con estadísticas de productos")
public class ProductStatsResponse {

    @Schema(description = "Total de productos")
    private Long totalProducts;

    @Schema(description = "Productos activos")
    private Long activeProducts;

    @Schema(description = "Productos sin stock")
    private Long outOfStockProducts;

    @Schema(description = "Estadísticas por categoría")
    private List<CategoryStat> categoryStats;
}

