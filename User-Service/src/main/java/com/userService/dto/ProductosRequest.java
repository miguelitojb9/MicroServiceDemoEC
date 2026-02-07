package com.userService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// Request para buscar múltiples productos
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductosRequest {
    private List<Long> productoIds;
}