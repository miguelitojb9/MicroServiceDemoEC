package com.productService.service;


import com.productService.dto.*;
import com.productService.entity.Product;
import com.productService.entity.ProductStatus;
import com.productService.exception.ResourceNotFoundException;
import com.productService.exception.ValidationException;
import com.productService.repository.ProductRepository;
import com.productService.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    private final ProductAuditService productAuditService;

    @Transactional(readOnly = true)
    @Cacheable(value = "productDetails", key = "#id")
    public ProductResponse getProductById(String id) {
        log.info("Obteniendo producto con ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        return convertToResponse(product);
    }


    @Transactional(readOnly = true)
    @Cacheable(value = "productDetails", key = "#sku")
    public ProductResponse getProductBySku(String sku) {

        log.info("Obteniendo producto con SKU: {}", sku);

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con SKU: " + sku));

        log.info("Obteniendo producto con product: {}", product);

        return convertToResponse(product);

    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#page + '-' + #size + '-' + #sortBy")
    public Page<ProductResponse> getAllProducts(int page, int size, String sortBy, String direction) {
        log.info("Obteniendo todos los productos - página: {}, tamaño: {}", page, size);

        Sort.Direction sortDirection = "DESC".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Sort sort = Sort.by(sortDirection, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> products = productRepository.findAll(pageable);

        return products.map(this::convertToResponse);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "'search-' + #filter.hashCode()")
    public Page<ProductResponse> searchProducts(ProductFilterRequest filter) {
        log.info("Buscando productos con filtro: {}", filter);

        Specification<Product> spec = ProductSpecification.withFilter(filter);

        Sort.Direction sortDirection = "DESC".equalsIgnoreCase(filter.getSortDirection())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Sort sort = Sort.by(sortDirection, filter.getSortBy());
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);

        Page<Product> products = productRepository.findAll(spec, pageable);

        return products.map(this::convertToResponse);
    }


//    @Caching(evict = {
//            @CacheEvict(value = "products", allEntries = true),
//            @CacheEvict(value = "productCategories", allEntries = true),
//            @CacheEvict(value = "productBrands", allEntries = true)
//    })
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creando nuevo producto: {}", request.getName());

        // Validar SKU único
        if (request.getSku() != null && productRepository.existsBySku(request.getSku())) {
            throw new ValidationException("El SKU ya existe: " + request.getSku());
        }

        // Validar precio positivo
        if (request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El precio debe ser mayor que 0");
        }

        Product product = modelMapper.map(request, Product.class);

//        // Establecer valores por defecto
//        if (product.getAdditionalImages() == null && request.getAdditionalImages() != null) {
//            product.setAdditionalImages(request.getAdditionalImagesAsJson());
//        }

        product.setActive(true);
        product.setStatus(ProductStatus.ACTIVE);

        Product savedProduct = productRepository.save(product);

        // Auditoría
        productAuditService.logProductChange(savedProduct.getId(), "CREATE", null, null, null);

        log.info("Producto creado exitosamente con ID: {}", savedProduct.getId());

        return convertToResponse(savedProduct);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "productDetails", key = "#id"),
            @CacheEvict(value = "products", allEntries = true)
    })
    public ProductResponse updateProduct(String id, ProductRequest request) {
        log.info("Actualizando producto con ID: {}", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        // Validar SKU único (si cambia)
        if (request.getSku() != null &&
                !request.getSku().equals(existingProduct.getSku()) &&
                productRepository.existsBySkuAndIdNot(request.getSku(), id)) {
            throw new ValidationException("El SKU ya existe: " + request.getSku());
        }

        // Guardar valores antiguos para auditoría
        String oldName = existingProduct.getName();
        BigDecimal oldPrice = existingProduct.getPrice();
        Integer oldStock = existingProduct.getStock();

        // Actualizar campos
        modelMapper.map(request, existingProduct);

        if (request.getAdditionalImages() != null) {
            existingProduct.setAdditionalImages(request.getAdditionalImagesAsJson());
        }

        existingProduct.setUpdatedAt(LocalDateTime.now());

        Product updatedProduct = productRepository.save(existingProduct);

        // Auditoría de cambios específicos
        if (!oldName.equals(updatedProduct.getName())) {
            productAuditService.logProductChange(id, "UPDATE", "name", oldName, updatedProduct.getName());
        }
        if (!oldPrice.equals(updatedProduct.getPrice())) {
            productAuditService.logProductChange(id, "UPDATE", "price",
                    oldPrice.toString(), updatedProduct.getPrice().toString());
        }
        if (!oldStock.equals(updatedProduct.getStock())) {
            productAuditService.logProductChange(id, "UPDATE", "stock",
                    oldStock.toString(), updatedProduct.getStock().toString());
        }

        log.info("Producto actualizado exitosamente con ID: {}", id);

        return convertToResponse(updatedProduct);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "productDetails", key = "#id"),
            @CacheEvict(value = "products", allEntries = true)
    })
    public void deleteProduct(String id) {
        log.info("Eliminando producto con ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        // Soft delete - cambiar estado a INACTIVE
        product.setActive(false);
        product.setStatus(ProductStatus.INACTIVE);
        product.setUpdatedAt(LocalDateTime.now());

        productRepository.save(product);

        // Auditoría
        productAuditService.logProductChange(id, "DELETE", null, null, null);

        log.info("Producto marcado como inactivo con ID: {}", id);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "productDetails", key = "#id"),
            @CacheEvict(value = "products", allEntries = true)
    })
    public ProductResponse updateStock(String id, ProductStockUpdateRequest request) {
        log.info("Actualizando stock del producto ID: {} - cantidad: {}", id, request.getQuantity());

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        Integer oldStock = product.getStock();

        if (request.getQuantity() > 0) {
            product.increaseStock(request.getQuantity());
        } else if (request.getQuantity() < 0) {
            product.reduceStock(Math.abs(request.getQuantity()));
        }

        Product updatedProduct = productRepository.save(product);

        // Auditoría
        productAuditService.logProductChange(id, "STOCK_UPDATE", "stock",
                oldStock.toString(), updatedProduct.getStock().toString());

        log.info("Stock actualizado para producto ID: {} - nuevo stock: {}", id, updatedProduct.getStock());

        return convertToResponse(updatedProduct);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "productCategories", allEntries = true)
    })
    public List<ProductResponse> bulkUpdate(ProductBulkUpdateRequest request) {
        log.info("Actualización masiva de {} productos", request.getProductIds().size());

        List<Product> products = productRepository.findAllById(request.getProductIds());

        if (products.size() != request.getProductIds().size()) {
            throw new ValidationException("Algunos productos no fueron encontrados");
        }

        products.forEach(product -> {
            if (request.getPrice() != null) {
                product.setPrice(request.getPrice());
            }
            if (request.getDiscount() != null) {
                product.setDiscount(request.getDiscount());
            }
            if (request.getStatus() != null) {
                product.setStatus(request.getStatus());
            }
            if (request.getActive() != null) {
                product.setActive(request.getActive());
            }
            if (request.getFeatured() != null) {
                product.setFeatured(request.getFeatured());
            }
            if (request.getCategory() != null) {
                product.setCategory(request.getCategory());
            }
            product.setUpdatedAt(LocalDateTime.now());
        });

        List<Product> updatedProducts = productRepository.saveAll(products);

        // Auditoría
        products.forEach(product -> {
            productAuditService.logProductChange(product.getId(), "BULK_UPDATE", null, null, null);
        });

        log.info("Actualización masiva completada para {} productos", updatedProducts.size());

        return updatedProducts.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "'user-' + #userId + '-' + #page + '-' + #size")
    public Page<ProductResponse> getProductsByUser(String userId, int page, int size) {
        log.info("Obteniendo productos del usuario: {}", userId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> products = productRepository.findByUserId(userId, pageable);

        return products.map(this::convertToResponse);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "productCategories")
    public List<String> getAllCategories() {
        log.info("Obteniendo todas las categorías activas");
        return productRepository.findAllActiveCategories();
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "productBrands")
    public List<String> getAllBrands() {
        log.info("Obteniendo todas las marcas activas");
        return productRepository.findAllActiveBrands();
    }

    @Transactional(readOnly = true)
    public ProductStatsResponse getProductStats() {
        log.info("Obteniendo estadísticas de productos");

        Long totalProducts = productRepository.count();
        Long activeProducts = productRepository.countByActiveTrue();
        Long outOfStockProducts = productRepository.countByStockEqualsAndActiveTrue(0);

        List<Object[]> categoryStats = productRepository.getProductStatsByCategory();

        List<CategoryStat> categoryStatsList = categoryStats.stream()
                .map(row -> CategoryStat.builder()
                        .category((String) row[0])
                        .productCount((Long) row[1])
                        .totalStock((Long) row[2])
                        .averagePrice((Double) row[3])
                        .build())
                .collect(Collectors.toList());

        return ProductStatsResponse.builder()
                .totalProducts(totalProducts)
                .activeProducts(activeProducts)
                .outOfStockProducts(outOfStockProducts)
                .categoryStats(categoryStatsList)
                .build();
    }

    private ProductResponse convertToResponse(Product product) {
        ProductResponse response = modelMapper.map(product, ProductResponse.class);
        response.setAvailable(product.isAvailable());
        response.setDiscountedPrice(product.getDiscountedPrice());

        // Parsear imágenes adicionales
        if (product.getAdditionalImages() != null) {
            response.setAdditionalImagesFromJson(product.getAdditionalImages());
        }

        return response;
    }


}