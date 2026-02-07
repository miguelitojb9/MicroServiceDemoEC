package com.userService.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// ProductoDTO.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private String categoria;

    // Constructor para fallback
    public static ProductoDTO createDefault(Long id) {
        return new ProductoDTO(id, "Producto no disponible",
                "Información temporalmente no disponible",
                BigDecimal.ZERO, 0, "default");
    }
}