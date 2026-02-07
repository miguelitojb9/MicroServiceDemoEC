package com.productService.entity;

// Enum para estado del producto
public enum ProductStatus {
    ACTIVE,        // Activo y disponible
    INACTIVE,      // Inactivo (no visible)
    OUT_OF_STOCK,  // Sin stock
    DISCONTINUED,  // Descontinuado
    DRAFT,         // Borrador
    PENDING_REVIEW // Pendiente de revisión
}