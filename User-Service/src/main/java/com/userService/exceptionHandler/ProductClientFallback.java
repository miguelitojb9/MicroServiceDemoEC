package com.userService.exceptionHandler;
import com.userService.client.ProductClient;
import com.userService.dto.ProductResponse;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProductClientFallback implements ProductClient {

    private static final Logger logger = LoggerFactory.getLogger(ProductClientFallback.class);
    private final Counter fallbackCounter;

    @Autowired
    public ProductClientFallback(MeterRegistry meterRegistry) {
        this.fallbackCounter = Counter.builder("product.client.fallback.calls")
                .description("Número de veces que se activa el fallback de ProductClient")
                .register(meterRegistry);
    }

    @Override
    public List<ProductResponse> getUserProducts(String userId) {
        fallbackCounter.increment();
        logger.warn("Fallback activado para userId: {} - Total fallbacks: {}",
                userId, fallbackCounter.count());

        // Retorna información útil aunque sea mock
        return createInformativeFallback(userId);
    }

    @Override
    public List<ProductResponse> getUserProductsFallback(String userId, Throwable t) {
        fallbackCounter.increment();
        logger.error("Fallback por excepción - userId: {}, Error: {}", userId, t.getMessage(), t);

        return createInformativeFallback(userId);
    }

    private List<ProductResponse> createInformativeFallback(String userId) {
        List<ProductResponse> products = new ArrayList<>();

        ProductResponse infoProduct = new ProductResponse();
        infoProduct.setId("service-unavailable");
        infoProduct.setName("Servicio Temporalmente No Disponible");
        infoProduct.setDescription("El servicio de productos está siendo restaurado. Intente nuevamente en unos minutos.");
        infoProduct.setUserId(userId);
        infoProduct.setAvailable(false);
        products.add(infoProduct);
        return products;
    }
}