package com.userService.service;

import com.userService.client.ProductoFeignClient;
import com.userService.dto.ProductResponse;
import com.userService.entity.UserEntity;
import com.userService.exceptionHandler.ResourceNotFoundException;
import com.userService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProductService {

    private final UserRepository userRepository;
    private final ProductoFeignClient productoFeignClient;

    /**
     * Obtiene los productos asociados a un usuario desde el servicio de productos
     * Este es un ejemplo de comunicación entre microservicios
     */
    public List<ProductResponse> getUserProducts(String userId) {
        log.info("Obteniendo productos para usuario: {} desde servicio de productos", userId);
        
        // 1. Verificar que el usuario existe en nuestro servicio
        UserEntity user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        
        log.info("Usuario encontrado: {} - {}", user.getId(), user.getName());
        
        // 2. Comunicación con el servicio de productos via Feign Client
        try {
            ResponseEntity<Page<ProductResponse>> response = 
                    productoFeignClient.obtenerProductosPorUsuario(userId, 0, 50);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<ProductResponse> products = response.getBody().getContent();
                log.info("Se encontraron {} productos para el usuario {} en el servicio de productos", 
                        products.size(), userId);
                return products;
            } else {
                log.warn("Respuesta inválida del servicio de productos. Status: {}", 
                        response.getStatusCode());
                return List.of();
            }
        } catch (Exception e) {
            log.error("Error comunicándose con el servicio de productos para usuario: {}", userId, e);
            return List.of();
        }
    }

    /**
     * Verifica la conectividad entre servicios
     */
    public boolean checkProductServiceHealth() {
        try {
            ResponseEntity<Page<ProductResponse>> response = 
                    productoFeignClient.obtenerProductosPorUsuario("1", 0, 1);
            boolean isHealthy = response.getStatusCode().is2xxSuccessful();
            log.info("Verificación de salud del servicio de productos: {}", isHealthy);
            return isHealthy;
        } catch (Exception e) {
            log.error("El servicio de productos no está disponible", e);
            return false;
        }
    }

    /**
     * Obtiene información detallada de un producto específico
     */
    public ProductResponse getProductById(String productId) {
        log.info("Obteniendo información del producto: {}", productId);
        
        try {
            // Este sería un endpoint adicional en el Product Service
            // Por ahora usamos el endpoint existente como ejemplo
            ResponseEntity<Page<ProductResponse>> response = 
                    productoFeignClient.obtenerProductosPorUsuario("1", 0, 100);
            
            if (response.getBody() != null) {
                return response.getBody().getContent().stream()
                        .filter(p -> p.getId().equals(productId))
                        .findFirst()
                        .orElse(null);
            }
        } catch (Exception e) {
            log.error("Error obteniendo producto {}: {}", productId, e.getMessage());
        }
        
        return null;
    }
}
