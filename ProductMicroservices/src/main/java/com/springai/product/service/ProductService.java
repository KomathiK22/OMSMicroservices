package com.springai.product.service;

import com.springai.product.model.Product;
import com.springai.product.repository.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final MeterRegistry meterRegistry;
    
    private final Timer productQueryTimer = Timer.builder("product.query.time")
            .description("Time taken to query products")
            .register(meterRegistry);
    
    private final Counter productCreatedCounter = Counter.builder("product.created")
            .description("Number of products created")
            .register(meterRegistry);

    /**
     * Get all products with pagination
     */
    @CircuitBreaker(name = "product-service", fallbackMethod = "getAllProductsFallback")
    @Retry(name = "product-service")
    public Page<Product> getAllProducts(Pageable pageable) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            log.info("Fetching all products with pagination: {}", pageable);
            Page<Product> products = productRepository.findAll(pageable);
            log.info("Successfully fetched {} products", products.getTotalElements());
            return products;
        } finally {
            sample.stop(productQueryTimer);
        }
    }

    /**
     * Get all products without pagination
     */
    public List<Product> getAllProducts() {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            log.info("Fetching all products");
            List<Product> products = productRepository.findAll();
            log.info("Successfully fetched {} products", products.size());
            return products;
        } finally {
            sample.stop(productQueryTimer);
        }
    }

    /**
     * Get product by ID
     */
    @CircuitBreaker(name = "product-service", fallbackMethod = "getProductByIdFallback")
    @Retry(name = "product-service")
    public Optional<Product> getProductById(String id) {
        log.info("Fetching product with ID: {}", id);
        return productRepository.findById(id);
    }

    /**
     * Create a new product
     */
    @Transactional
    public Product createProduct(Product product) {
        log.info("Creating new product: {}", product.getName());
        
        // Validate business rules
        validateProduct(product);
        
        // Set creation timestamp
        product.onCreate();
        
        Product savedProduct = productRepository.save(product);
        productCreatedCounter.increment();
        
        log.info("Successfully created product with ID: {}", savedProduct.getId());
        return savedProduct;
    }

    /**
     * Update an existing product
     */
    @Transactional
    public Product updateProduct(String id, Product productDetails) {
        log.info("Updating product with ID: {}", id);
        
        return productRepository.findById(id)
                .map(existingProduct -> {
                    // Update fields
                    existingProduct.setName(productDetails.getName());
                    existingProduct.setDescription(productDetails.getDescription());
                    existingProduct.setPrice(productDetails.getPrice());
                    existingProduct.setCategory(productDetails.getCategory());
                    existingProduct.setStockQuantity(productDetails.getStockQuantity());
                    existingProduct.setMinStockLevel(productDetails.getMinStockLevel());
                    existingProduct.setWeight(productDetails.getWeight());
                    existingProduct.setSku(productDetails.getSku());
                    existingProduct.setImageUrls(productDetails.getImageUrls());
                    existingProduct.setTags(productDetails.getTags());
                    existingProduct.setIsActive(productDetails.getIsActive());
                    
                    // Set update timestamp
                    existingProduct.onUpdate();
                    
                    Product updatedProduct = productRepository.save(existingProduct);
                    log.info("Successfully updated product with ID: {}", id);
                    return updatedProduct;
                })
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
    }

    /**
     * Delete a product
     */
    @Transactional
    public void deleteProduct(String id) {
        log.info("Deleting product with ID: {}", id);
        
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            log.info("Successfully deleted product with ID: {}", id);
        } else {
            throw new RuntimeException("Product not found with ID: " + id);
        }
    }

    /**
     * Search products by name
     */
    @CircuitBreaker(name = "product-service", fallbackMethod = "searchProductsFallback")
    public List<Product> searchProducts(String name) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            log.info("Searching products with name: {}", name);
            List<Product> products = productRepository.findByNameContainingIgnoreCase(name);
            log.info("Found {} products matching search criteria", products.size());
            return products;
        } finally {
            sample.stop(productQueryTimer);
        }
    }

    /**
     * Get products by category
     */
    public List<Product> getProductsByCategory(String category) {
        log.info("Fetching products by category: {}", category);
        return productRepository.findByCategoryIgnoreCase(category);
    }

    /**
     * Get low stock products
     */
    public List<Product> getLowStockProducts(Integer threshold) {
        log.info("Fetching low stock products with threshold: {}", threshold);
        return productRepository.findLowStockProducts(threshold);
    }

    /**
     * Get products by price range
     */
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("Fetching products by price range: {} - {}", minPrice, maxPrice);
        return productRepository.findByPriceBetween(minPrice.doubleValue(), maxPrice.doubleValue());
    }

    /**
     * Update stock quantity
     */
    @Transactional
    public Product updateStock(String productId, Integer newQuantity) {
        log.info("Updating stock for product {} to {}", productId, newQuantity);
        
        return productRepository.findById(productId)
                .map(product -> {
                    product.setStockQuantity(newQuantity);
                    product.onUpdate();
                    Product updatedProduct = productRepository.save(product);
                    log.info("Successfully updated stock for product {}", productId);
                    return updatedProduct;
                })
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));
    }

    /**
     * Reduce stock quantity
     */
    @Transactional
    public Product reduceStock(String productId, Integer quantity) {
        log.info("Reducing stock for product {} by {}", productId, quantity);
        
        return productRepository.findById(productId)
                .map(product -> {
                    if (product.getStockQuantity() >= quantity) {
                        product.reduceStock(quantity);
                        Product updatedProduct = productRepository.save(product);
                        log.info("Successfully reduced stock for product {}", productId);
                        return updatedProduct;
                    } else {
                        throw new RuntimeException("Insufficient stock for product: " + productId);
                    }
                })
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));
    }

    /**
     * Get product by SKU
     */
    public Optional<Product> getProductBySku(String sku) {
        log.info("Fetching product by SKU: {}", sku);
        return productRepository.findBySku(sku);
    }

    /**
     * Get product statistics
     */
    public ProductStatistics getProductStatistics() {
        log.info("Calculating product statistics");
        
        long totalProducts = productRepository.count();
        long activeProducts = productRepository.findByIsActiveTrue().size();
        
        return ProductStatistics.builder()
                .totalProducts(totalProducts)
                .activeProducts(activeProducts)
                .inactiveProducts(totalProducts - activeProducts)
                .build();
    }

    // Fallback methods for circuit breaker
    public Page<Product> getAllProductsFallback(Pageable pageable, Exception ex) {
        log.error("Fallback method called for getAllProducts", ex);
        return Page.empty();
    }

    public Optional<Product> getProductByIdFallback(String id, Exception ex) {
        log.error("Fallback method called for getProductById", ex);
        return Optional.empty();
    }

    public List<Product> searchProductsFallback(String name, Exception ex) {
        log.error("Fallback method called for searchProducts", ex);
        return List.of();
    }

    // Private helper methods
    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Product price must be greater than 0");
        }
        
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Product category is required");
        }
        
        if (product.getStockQuantity() == null || product.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        
        // Check for duplicate name
        if (productRepository.existsByNameIgnoreCase(product.getName())) {
            throw new IllegalArgumentException("Product with name '" + product.getName() + "' already exists");
        }
        
        // Check for duplicate SKU if provided
        if (product.getSku() != null && productRepository.existsBySku(product.getSku())) {
            throw new IllegalArgumentException("Product with SKU '" + product.getSku() + "' already exists");
        }
    }

    // Inner class for statistics
    @lombok.Data
    @lombok.Builder
    public static class ProductStatistics {
        private long totalProducts;
        private long activeProducts;
        private long inactiveProducts;
    }
}
