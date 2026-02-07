# 🔄 Comunicación entre Microservicios - Ejemplo Práctico

## 📋 Overview

Este documento explica el ejemplo de comunicación entre microservicios implementado en el proyecto E-commerce Demo, específicamente la comunicación entre el **User Service** y el **Product Service**.

## 🏗️ Arquitectura de Comunicación

```
┌─────────────────┐    HTTP/REST    ┌─────────────────┐
│   User Service  │ ◄──────────────► │ Product Service │
│     :8082       │                  │     :8081       │
│                 │                  │                 │
│ - UserController│                  │ - ProductController│
│ - UserProduct   │                  │ - ProductService │
│   Service       │                  │ - ProductEntity │
│                 │                  │                 │
└─────────────────┘                  └─────────────────┘
         │                                   │
         │                                   │
    ┌────▼────┐                         ┌────▼────┐
    │   H2    │                         │   H2    │
    │Database │                         │Database │
    └─────────┘                         └─────────┘
```

## 🔧 Tecnologías de Comunicación

### 1. **Spring Cloud OpenFeign**
- **Propósito**: Cliente HTTP declarativo para comunicación entre servicios
- **Ventajas**: 
  - Simplifica llamadas HTTP REST
  - Integración con Load Balancer
  - Soporte para Circuit Breakers
  - Logging automático

### 2. **Circuit Breaker (Resilience4J)**
- **Propósito**: Prevenir fallos en cascada
- **Configuración**:
  ```yaml
  resilience4j:
    circuitbreaker:
      instances:
        productoService:
          failureRateThreshold: 50
          waitDurationInOpenState: 10s
          slidingWindowSize: 10
  ```

### 3. **Service Discovery (Eureka)**
- **Propósito**: Descubrimiento automático de servicios
- **Beneficios**: 
  - No requiere URLs hardcodeadas
  - Balanceo de carga automático
  - Health checking

## 📡 Endpoints de Comunicación

### User Service (Consumidor)

#### 1. **Obtener Productos del Usuario**
```http
GET /api/users/{usuarioId}/productos
```
**Flujo:**
1. User Service recibe request
2. Verifica que el usuario existe en su BD
3. Llama a Product Service via Feign Client
4. Product Service retorna productos del usuario
5. User Service retorna respuesta al cliente

#### 2. **Verificar Conectividad**
```http
GET /api/users/health/product-service
```
**Propósito:** Verificar que Product Service está disponible

#### 3. **Obtener Información de Producto**
```http
GET /api/users/productos/{productId}
```
**Propósito:** Demostrar comunicación para obtener detalles específicos

### Product Service (Productor)

#### 1. **Endpoint de Integración**
```http
GET /api/products/usuario/{usuarioId}
```
**Propósito:** Proporcionar productos de un usuario específico

#### 2. **Endpoint Batch**
```http
POST /api/products/batch
```
**Propósito:** Obtener múltiples productos por IDs

## 💻 Implementación Detallada

### 1. **Feign Client Configuration**
```java
@FeignClient(
    name = "producto-service",
    url = "${producto.service.url}",
    fallback = ProductoFeignClientFallback.class
)
public interface ProductoFeignClient {
    
    @GetMapping("/usuario/{userId}")
    ResponseEntity<Page<ProductResponse>> obtenerProductosPorUsuario(
        @PathVariable("userId") String userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size);
    
    @PostMapping("/batch")
    ResponseEntity<List<ProductResponse>> obtenerProductosBatch(
        @RequestBody List<String> productoIds);
}
```

### 2. **Service Layer - User Service**
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class UserProductService {
    
    private final UserRepository userRepository;
    private final ProductoFeignClient productoFeignClient;
    
    public List<ProductResponse> getUserProducts(String userId) {
        // 1. Verificar usuario local
        UserEntity user = userRepository.findById(Long.valueOf(userId))
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        // 2. Comunicación con Product Service
        try {
            ResponseEntity<Page<ProductResponse>> response = 
                productoFeignClient.obtenerProductosPorUsuario(userId, 0, 50);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody().getContent();
            }
        } catch (Exception e) {
            log.error("Error comunicándose con Product Service", e);
        }
        
        return List.of();
    }
}
```

### 3. **Fallback Implementation**
```java
@Component
public class ProductoFeignClientFallback implements ProductoFeignClient {
    
    @Override
    public ResponseEntity<Page<ProductResponse>> obtenerProductosPorUsuario(
            String userId, int page, int size) {
        log.warn("Fallback activado para usuario: {}", userId);
        Page<ProductResponse> emptyPage = new PageImpl<>(Collections.emptyList());
        return ResponseEntity.ok(emptyPage);
    }
}
```

### 4. **Controller Layer**
```java
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    
    private final UserProductService userProductService;
    
    @GetMapping("/{usuarioId}/productos")
    public ResponseEntity<List<ProductResponse>> getUserProducts(
            @PathVariable String usuarioId) {
        
        log.info("Obteniendo productos para usuario: {}", usuarioId);
        List<ProductResponse> productos = userProductService.getUserProducts(usuarioId);
        return ResponseEntity.ok(productos);
    }
}
```

## 🔄 Flujo Complejo de Comunicación

### Escenario: Cliente solicita productos de un usuario

```
1. Cliente → User Service
   GET /api/users/123/productos

2. User Service → UserProductService
   getUserProducts("123")

3. UserProductService → UserRepository
   findById(123L) // Verificar usuario local

4. UserProductService → ProductoFeignClient
   obtenerProductosPorUsuario("123", 0, 50)

5. Feign Client → Product Service
   GET /api/products/usuario/123?page=0&size=50

6. Product Service → ProductService
   getProductsByUser("123", 0, 50)

7. ProductService → ProductRepository
   findByUserId("123", Pageable)

8. Product Service → User Service
   Page<ProductResponse>

9. User Service → Cliente
   List<ProductResponse>
```

## 🛡️ Patrones de Resiliencia

### 1. **Circuit Breaker**
- **Estado CERRADO**: Operación normal
- **Estado ABIERTO**: Bloquea llamadas después de fallos
- **Estado SEMIABIERTO**: Prueba si el servicio se recuperó

### 2. **Retry**
```java
@Retry(name = "productoService", maxAttempts = 3)
public List<ProductResponse> getUserProducts(String userId) {
    // Lógica con reintentos automáticos
}
```

### 3. **Timeout**
```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 5000
        readTimeout: 30000
```

## 📊 Monitoreo y Logging

### 1. **Logging Structurado**
```java
log.info("Obteniendo productos para usuario: {}", userId);
log.warn("Fallback activado para usuario: {}", userId);
log.error("Error en comunicación con Product Service", e);
```

### 2. **Health Checks**
```java
@GetMapping("/health/product-service")
public ResponseEntity<String> checkProductServiceHealth() {
    boolean isHealthy = userProductService.checkProductServiceHealth();
    return isHealthy ? 
        ResponseEntity.ok("Servicio disponible") :
        ResponseEntity.status(503).body("Servicio no disponible");
}
```

## 🧪 Testing de Comunicación

### 1. **Unit Tests**
```java
@MockBean
private ProductoFeignClient productoFeignClient;

@Test
void shouldGetUserProducts() {
    // Given
    when(productoFeignClient.obtenerProductosPorUsuario("123", 0, 50))
        .thenReturn(ResponseEntity.ok(mockPage));
    
    // When
    List<ProductResponse> result = userProductService.getUserProducts("123");
    
    // Then
    assertThat(result).hasSize(2);
}
```

### 2. **Integration Tests**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "producto.service.url=http://localhost:8081/api/products"
})
class UserProductServiceIntegrationTest {
    // Tests con servicios reales
}
```

## 🚀 Mejoras Futuras

### 1. **Caching**
```java
@Cacheable(value = "userProducts", key = "#userId")
public List<ProductResponse> getUserProducts(String userId) {
    // Implementación con caché
}
```

### 2. **Async Communication**
```java
@Async
public CompletableFuture<List<ProductResponse>> getUserProductsAsync(String userId) {
    // Comunicación asíncrona
}
```

### 3. **Event-Driven Architecture**
```java
@EventListener
public void handleProductUpdated(ProductUpdatedEvent event) {
    // Reacción a eventos de otros servicios
}
```

## 📈 Métricas Importantes

### 1. **Latencia**
- Tiempo de respuesta promedio
- Percentiles 95th, 99th

### 2. **Disponibilidad**
- Uptime del servicio
- Tasa de éxito/fallo

### 3. **Rendimiento**
- Requests por segundo
- Throughput

## 🔍 Troubleshooting Común

### 1. **Connection Timeout**
```bash
# Verificar que el servicio está corriendo
curl http://localhost:8081/actuator/health
```

### 2. **Service Discovery**
```bash
# Verificar registro en Eureka
curl http://localhost:8761/eureka/apps
```

### 3. **Circuit Breaker Open**
```bash
# Verificar estado del circuit breaker
curl http://localhost:8082/actuator/health
```

## 📝 Resumen

Este ejemplo demuestra:

✅ **Comunicación síncrona** entre microservicios  
✅ **Resiliencia** con Circuit Breakers y Fallbacks  
✅ **Service Discovery** con Eureka  
✅ **Logging y monitoreo** adecuados  
✅ **Testing** de integración  
✅ **Documentación** con OpenAPI  

La implementación sigue las mejores prácticas para comunicación entre microservicios en Spring Cloud, proporcionando una base sólida para arquitecturas más complejas.
