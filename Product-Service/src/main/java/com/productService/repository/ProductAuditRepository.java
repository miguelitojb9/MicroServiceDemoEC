package com.productService.repository;



import com.productService.entity.ProductAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductAuditRepository extends JpaRepository<ProductAudit, Long> {

    List<ProductAudit> findByProductIdOrderByChangedAtDesc(String productId);

    Page<ProductAudit> findByProductId(String productId, Pageable pageable);

    List<ProductAudit> findByChangedByAndChangedAtBetween(
            String changedBy,
            LocalDateTime startDate,
            LocalDateTime endDate);
}