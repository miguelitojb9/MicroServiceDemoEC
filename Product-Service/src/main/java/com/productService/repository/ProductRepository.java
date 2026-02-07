package com.productService.repository;

import com.productService.entity.Product;
import com.productService.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,String>, JpaSpecificationExecutor<Product> {

    // Búsqueda básica
    Optional<Product> findBySku(String sku);

    // Búsqueda por usuario (vendedor)
    Page<Product> findByUserId(String userId, Pageable pageable);

    List<Product> findByUserIdAndActiveTrue(String userId);

    // Búsqueda por categoría
    Page<Product> findByCategoryAndActiveTrue(String category, Pageable pageable);

    Page<Product> findByCategoryAndSubCategoryAndActiveTrue(String category, String subCategory, Pageable pageable);

    // Búsqueda por estado
    Page<Product> findByStatus(ProductStatus status, Pageable pageable);

    // Búsqueda por rango de precios
    Page<Product> findByPriceBetweenAndActiveTrue(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    // Búsqueda por marca
    Page<Product> findByBrandAndActiveTrue(String brand, Pageable pageable);

    // Búsqueda de productos destacados
    Page<Product> findByFeaturedTrueAndActiveTrue(Pageable pageable);

    // Búsqueda por disponibilidad
    Page<Product> findByStockGreaterThanAndActiveTrue(Integer minStock, Pageable pageable);

    // Búsqueda por nombre (like)
    Page<Product> findByNameContainingIgnoreCaseAndActiveTrue(String name, Pageable pageable);

    // Consultas personalizadas
    @Query("SELECT p FROM Product p WHERE " +
            "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:category IS NULL OR p.category = :category) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
            "(:inStock IS NULL OR (:inStock = true AND p.stock > 0) OR (:inStock = false AND p.stock = 0)) AND " +
            "(:featured IS NULL OR p.featured = :featured) AND " +
            "p.active = true")
    Page<Product> searchProducts(
            @Param("search") String search,
            @Param("category") String category,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("inStock") Boolean inStock,
            @Param("featured") Boolean featured,
            Pageable pageable);

    // Actualización masiva de stock
    @Modifying
    @Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :productId AND p.stock >= :quantity")
    int reduceStock(@Param("productId") String productId, @Param("quantity") Integer quantity);

    @Modifying
    @Query("UPDATE Product p SET p.stock = p.stock + :quantity WHERE p.id = :productId")
    int increaseStock(@Param("productId") String productId, @Param("quantity") Integer quantity);

    // Consultas de agregación
    @Query("SELECT COUNT(p) FROM Product p WHERE p.userId = :userId AND p.active = true")
    Long countActiveProductsByUser(@Param("userId") String userId);

    @Query("SELECT COALESCE(SUM(p.stock), 0) FROM Product p WHERE p.userId = :userId AND p.active = true")
    Long sumStockByUser(@Param("userId") String userId);

    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.active = true ORDER BY p.category")
    List<String> findAllActiveCategories();

    @Query("SELECT DISTINCT p.brand FROM Product p WHERE p.active = true AND p.brand IS NOT NULL ORDER BY p.brand")
    List<String> findAllActiveBrands();

    // Consultas para análisis
    @Query("SELECT p.category, COUNT(p), SUM(p.stock), AVG(p.price) FROM Product p " +
            "WHERE p.active = true GROUP BY p.category")
    List<Object[]> getProductStatsByCategory();

    // Verificación de existencia
    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, String id);

    // Count by active
    Long countByActiveTrue();

    Long countByStockEqualsAndActiveTrue(Integer stock);

}