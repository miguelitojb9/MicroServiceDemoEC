package com.productService.service;



import com.productService.entity.ProductAudit;
import com.productService.repository.ProductAuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductAuditService {

    private final ProductAuditRepository productAuditRepository;

    @Transactional
    public void logProductChange(String productId, String action, String fieldName,
                                 String oldValue, String newValue) {
        ProductAudit audit = ProductAudit.builder()
                .productId(productId)
                .action(action)
                .fieldName(fieldName)
                .oldValue(oldValue)
                .newValue(newValue)
                .changedBy("system") // En una app real, obtendrías del contexto de seguridad
                .changedAt(LocalDateTime.now())
                .build();

        productAuditRepository.save(audit);
        log.debug("Auditoría registrada para producto {} - acción: {}", productId, action);
    }

    @Transactional
    public void logProductChange(String productId, String action, String changedBy) {
        logProductChange(productId, action, null, null, changedBy);
    }
}