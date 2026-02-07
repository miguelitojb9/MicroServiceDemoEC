package com.productService.dto;


import com.productService.entity.ProductStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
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
@Schema(description = "DTO para crear o actualizar un producto")
public class ProductRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 200, message = "El nombre debe tener entre 3 y 200 caracteres")
    @Schema(description = "Nombre del producto", example = "Laptop Gamer Dell", required = true)
    private String name;

    @Size(max = 2000, message = "La descripción no puede exceder los 2000 caracteres")
    @Schema(description = "Descripción detallada del producto", example = "Laptop para gaming con procesador i7 y RTX 3060")
    private String description;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
    @Schema(description = "Precio del producto", example = "1299.99", required = true)
    private BigDecimal price;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Schema(description = "Cantidad disponible en inventario", example = "50", required = true)
    private Integer stock;

    @NotBlank(message = "La categoría es obligatoria")
    @Schema(description = "Categoría principal del producto", example = "Electrónica", required = true)
    private String category;

    @Schema(description = "Subcategoría del producto", example = "Laptops")
    private String subCategory;

    @Schema(description = "Marca del producto", example = "Dell")
    private String brand;

    @Schema(description = "SKU único del producto", example = "LAP-DEL-001")
    private String sku;

    @Schema(description = "URL de la imagen principal", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "Lista de URLs de imágenes adicionales", example = "[]")
    private List<String> additionalImages;

    @DecimalMin(value = "0.0", message = "El descuento no puede ser negativo")
    @DecimalMax(value = "100.0", message = "El descuento no puede exceder el 100%")
    @Schema(description = "Porcentaje de descuento", example = "15.5")
    private BigDecimal discount;

    @Schema(description = "Indica si el producto es destacado", example = "true")
    private boolean featured;

    @Schema(description = "Peso del producto en kg", example = "2.5")
    private Double weight;

    @Schema(description = "Dimensiones (ancho x alto x profundidad)", example = "30x20x5 cm")
    private String dimensions;

    @NotNull(message = "El ID del usuario es obligatorio")
    @Schema(description = "ID del usuario (vendedor) dueño del producto", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
    private String userId;

    @Schema(description = "Estado del producto", example = "ACTIVE")
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;

    // Método para convertir images list a JSON string
    @JsonProperty("additionalImages")
    public String getAdditionalImagesAsJson() {
        if (additionalImages == null || additionalImages.isEmpty()) {
            return null;
        }
        return String.join(",", additionalImages);
    }
}