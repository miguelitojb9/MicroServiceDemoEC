package com.productService.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para actualizar el stock de un producto")
public class ProductStockUpdateRequest {

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Schema(description = "Cantidad a ajustar (positiva para aumentar, negativa para reducir)", example = "10", required = true)
    private Integer quantity;

    @Schema(description = "Motivo del ajuste", example = "Reabastecimiento de inventario")
    private String reason;

    @Schema(description = "ID de la orden relacionada (si aplica)", example = "ORD-12345")
    private String orderId;
}
