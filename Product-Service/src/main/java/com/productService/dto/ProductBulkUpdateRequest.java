package com.productService.dto;


import com.productService.entity.ProductStatus;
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
@Schema(description = "DTO para actualización masiva de productos")
public class ProductBulkUpdateRequest {

    @Schema(description = "IDs de los productos a actualizar", required = true)
    private List<String> productIds;

    @Schema(description = "Nuevo precio (opcional)")
    private BigDecimal price;

    @Schema(description = "Nuevo descuento (opcional)")
    private BigDecimal discount;

    @Schema(description = "Nuevo estado (opcional)")
    private ProductStatus status;

    @Schema(description = "Activar/desactivar (opcional)")
    private Boolean active;

    @Schema(description = "Marcar como destacado (opcional)")
    private Boolean featured;

    @Schema(description = "Nueva categoría (opcional)")
    private String category;
}