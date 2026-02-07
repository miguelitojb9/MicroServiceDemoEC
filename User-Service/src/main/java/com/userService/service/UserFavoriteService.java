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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserFavoriteService {

    private final UserRepository userRepository;
    private final ProductoFeignClient productoFeignClient;

    @Transactional(readOnly = true)
    public List<ProductResponse> getFavoriteProducts(Long userId) {
        log.info("Obteniendo productos favoritos para usuario: {}", userId);
        
        // 1. Verificar que el usuario existe
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        
        // 2. Obtener IDs de productos favoritos
        Set<String> favoriteProductIds = user.getFavoriteProductIds();
        
        if (favoriteProductIds.isEmpty()) {
            log.info("El usuario {} no tiene productos favoritos", userId);
            return List.of();
        }
        
        // 3. Consultar productos al servicio de productos
        try {
            ResponseEntity<List<ProductResponse>> response = 
                    productoFeignClient.obtenerProductosBatch(List.copyOf(favoriteProductIds));
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("Se encontraron {} productos favoritos para usuario {}", 
                        response.getBody().size(), userId);
                return response.getBody();
            } else {
                log.warn("Respuesta inválida del servicio de productos para usuario {}", userId);
                return List.of();
            }
        } catch (Exception e) {
            log.error("Error obteniendo productos favoritos para usuario {}", userId, e);
            return List.of();
        }
    }

    @Transactional
    public void addFavoriteProduct(Long userId, String productId) {
        log.info("Agregando producto {} a favoritos del usuario {}", productId, userId);
        
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        
        user.getFavoriteProductIds().add(productId);
        userRepository.save(user);
        
        log.info("Producto {} agregado a favoritos del usuario {}", productId, userId);
    }

    @Transactional
    public void removeFavoriteProduct(Long userId, String productId) {
        log.info("Removiendo producto {} de favoritos del usuario {}", productId, userId);
        
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        
        user.getFavoriteProductIds().remove(productId);
        userRepository.save(user);
        
        log.info("Producto {} removido de favoritos del usuario {}", productId, userId);
    }

    @Transactional(readOnly = true)
    public boolean isProductFavorite(Long userId, String productId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        
        return user.getFavoriteProductIds().contains(productId);
    }
}
