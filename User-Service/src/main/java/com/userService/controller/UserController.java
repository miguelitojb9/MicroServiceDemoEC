package com.userService.controller;




import com.userService.dto.*;
import com.userService.entity.UserEntity;
import com.userService.service.ProductoIntegrationService;
import com.userService.service.UserService;
import com.userService.service.UserProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService  userService;
    private final ProductoIntegrationService productoIntegrationService;
    private final UserProductService userProductService;

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve a list of all users in the system.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Returns a single user by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResponse> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new user", description = "Creates a new user and returns it")
    @ApiResponse(responseCode = "201", description = "User created successfully")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserRequest request){
        UserResponse createdUser = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Updates an existing user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserRequest request
    ){
        UserResponse updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/change-password/{id}")
    @Operation(summary = "Update user", description = "Updates an existing user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResponse> changePasswordUser(
            @PathVariable String id,
            @Valid @RequestBody UserChangedPassword request
    ){
        UserResponse updatedUser = userService.changePassword(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Deletes a user by ID")
    @ApiResponse(responseCode = "204", description = "User deleted successfully")
    public  ResponseEntity<UserResponse> deleteUser(
            @PathVariable String id
    ){
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }


    /**
     * Obtiene los productos de un usuario desde el servicio de productos
     * Este método demuestra la comunicación entre microservicios
     */
    @GetMapping("/{usuarioId}/productos")
    @Operation(summary = "Obtener productos del usuario", 
              description = "Obtiene los productos asociados a un usuario desde el servicio de productos (comunicación entre microservicios)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Productos obtenidos exitosamente del servicio de productos"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "503", description = "Servicio de productos no disponible")
    })
    public ResponseEntity<List<ProductResponse>> getUserProducts(
            @PathVariable String usuarioId) {
        
        log.info("Solicitud recibida para obtener productos del usuario: {}", usuarioId);
        
        List<ProductResponse> productos = userProductService.getUserProducts(usuarioId);
        
        log.info("Retornando {} productos para el usuario: {}", productos.size(), usuarioId);
        return ResponseEntity.ok(productos);
    }

    /**
     * Verifica la conectividad con el servicio de productos
     */
    @GetMapping("/health/product-service")
    @Operation(summary = "Verificar conectividad con servicio de productos", 
              description = "Verifica si el servicio de productos está disponible")
    @ApiResponse(responseCode = "200", description = "Conectividad verificada")
    public ResponseEntity<String> checkProductServiceHealth() {
        
        boolean isHealthy = userProductService.checkProductServiceHealth();
        
        if (isHealthy) {
            return ResponseEntity.ok("Servicio de productos disponible");
        } else {
            return ResponseEntity.status(503).body("Servicio de productos no disponible");
        }
    }

    /**
     * Obtiene información de un producto específico (ejemplo de comunicación)
     */
    @GetMapping("/productos/{productId}")
    @Operation(summary = "Obtener información de producto", 
              description = "Obtiene información detallada de un producto desde el servicio de productos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "503", description = "Servicio de productos no disponible")
    })
    public ResponseEntity<ProductResponse> getProductInfo(
            @PathVariable String productId) {
        
        log.info("Solicitud recibida para obtener información del producto: {}", productId);
        
        ProductResponse product = userProductService.getProductById(productId);
        
        if (product != null) {
            return ResponseEntity.ok(product);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
