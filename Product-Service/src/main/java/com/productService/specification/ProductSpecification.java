package com.productService.specification;

import com.productService.dto.ProductFilterRequest;
import com.productService.entity.Product;
import com.productService.entity.ProductStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> withFilter(ProductFilterRequest filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filtro por término de búsqueda
            if (filter.getSearchTerm() != null && !filter.getSearchTerm().isEmpty()) {
                String searchTerm = "%" + filter.getSearchTerm().toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")), searchTerm);
                Predicate descPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), searchTerm);
                predicates.add(criteriaBuilder.or(namePredicate, descPredicate));
            }

            // Filtro por categoría
            if (filter.getCategory() != null && !filter.getCategory().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("category"), filter.getCategory()));
            }

            // Filtro por subcategoría
            if (filter.getSubCategory() != null && !filter.getSubCategory().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("subCategory"), filter.getSubCategory()));
            }

            // Filtro por marca
            if (filter.getBrand() != null && !filter.getBrand().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("brand"), filter.getBrand()));
            }

            // Filtro por rango de precio
            if (filter.getMinPrice() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }
            if (filter.getMaxPrice() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }

            // Filtro por stock
            if (filter.getInStock() != null) {
                if (filter.getInStock()) {
                    predicates.add(criteriaBuilder.greaterThan(root.get("stock"), 0));
                } else {
                    predicates.add(criteriaBuilder.equal(root.get("stock"), 0));
                }
            }

            // Filtro por destacado
            if (filter.getFeatured() != null) {
                predicates.add(criteriaBuilder.equal(root.get("featured"), filter.getFeatured()));
            }

            // Filtro por activo
            if (filter.getActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("active"), filter.getActive()));
            } else {
                // Por defecto, solo mostrar activos
                predicates.add(criteriaBuilder.equal(root.get("active"), true));
            }

            // Filtro por usuario
            if (filter.getUserId() != null && !filter.getUserId().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("userId"), filter.getUserId()));
            }

            // Filtro por rating mínimo
            if (filter.getMinRating() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("rating"), filter.getMinRating()));
            }

            // Filtro por estados
            if (filter.getStatuses() != null && !filter.getStatuses().isEmpty()) {
                List<Predicate> statusPredicates = new ArrayList<>();
                for (String statusStr : filter.getStatuses()) {
                    try {
                        ProductStatus status = ProductStatus.valueOf(statusStr.toUpperCase());
                        statusPredicates.add(criteriaBuilder.equal(root.get("status"), status));
                    } catch (IllegalArgumentException e) {
                        // Ignorar estados inválidos
                    }
                }
                if (!statusPredicates.isEmpty()) {
                    predicates.add(criteriaBuilder.or(statusPredicates.toArray(new Predicate[0])));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
