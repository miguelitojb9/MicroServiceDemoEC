package com.productService.dto;


import com.productService.entity.ProductStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "DTO de respuesta para productos")
public class ProductResponse {

    @Schema(description = "ID único del producto", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;

    @Schema(description = "Nombre del producto", example = "Laptop Gamer Dell")
    private String name;

    @Schema(description = "Descripción del producto", example = "Laptop para gaming con procesador i7")
    private String description;

    @Schema(description = "Precio original", example = "1299.99")
    private BigDecimal price;

    @Schema(description = "Precio con descuento aplicado", example = "1099.99")
    private BigDecimal discountedPrice;

    @Schema(description = "Porcentaje de descuento", example = "15.5")
    private BigDecimal discount;

    @Schema(description = "Stock disponible", example = "50")
    private Integer stock;

    @Schema(description = "Categoría principal", example = "Electrónica")
    private String category;

    @Schema(description = "Subcategoría", example = "Laptops")
    private String subCategory;

    @Schema(description = "Marca", example = "Dell")
    private String brand;

    @Schema(description = "SKU único", example = "LAP-DEL-001")
    private String sku;

    @Schema(description = "URL imagen principal", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "URLs de imágenes adicionales")
    private List<String> additionalImages;

    @Schema(description = "Indica si es destacado", example = "true")
    private boolean featured;

    @Schema(description = "Indica si está activo", example = "true")
    private boolean active;

    @Schema(description = "Rating promedio", example = "4.5")
    private BigDecimal rating;

    @Schema(description = "Número de reviews", example = "120")
    private Integer reviewCount;

    @Schema(description = "Peso en kg", example = "2.5")
    private Double weight;

    @Schema(description = "Dimensiones", example = "30x20x5 cm")
    private String dimensions;

    @Schema(description = "ID del usuario vendedor", example = "550e8400-e29b-41d4-a716-446655440000")
    private String userId;

    @Schema(description = "Estado del producto", example = "ACTIVE")
    private ProductStatus status;

    @Schema(description = "Indica si está disponible", example = "true")
    private boolean available;

    @Schema(description = "Fecha de creación")
    private LocalDateTime createdAt;

    @Schema(description = "Fecha de última actualización")
    private LocalDateTime updatedAt;

    @Schema(description = "Creado por")
    private String createdBy;

    @Schema(description = "Actualizado por")
    private String updatedBy;

    // Método para parsear JSON string a lista
    @JsonProperty("additionalImages")
    public void setAdditionalImagesFromJson(String imagesJson) {
        if (imagesJson != null && !imagesJson.isEmpty()) {
            this.additionalImages = List.of(imagesJson.split(","));
        }
    }
}
