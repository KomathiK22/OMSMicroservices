package com.springai.product.controller;

import com.springai.product.model.Product;
import com.springai.product.service.ProductService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "APIs for managing products")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productService;

    /**
     * Get all products with pagination
     */
    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieve all products with pagination support")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @CircuitBreaker(name = "product-service", fallbackMethod = "getAllProductsFallback")
    @RateLimiter(name = "product-service")
    @Bulkhead(name = "product-service")
    public ResponseEntity<Page<Product>> getAllProducts(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        log.info("Getting all products with pagination: {}", pageable);
        Page<Product> products = productService.getAllProducts(pageable);
        return ResponseEntity.ok(products);
    }

    /**
     * Get all products without pagination
     */
    @GetMapping("/all")
    @Operation(summary = "Get all products (no pagination)", description = "Retrieve all products without pagination")
    @CircuitBreaker(name = "product-service", fallbackMethod = "getAllProductsListFallback")
    @RateLimiter(name = "product-service")
    public ResponseEntity<List<Product>> getAllProductsList() {
        log.info("Getting all products without pagination");
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Get product by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieve a specific product by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @CircuitBreaker(name = "product-service", fallbackMethod = "getProductByIdFallback")
    @Retry(name = "product-service")
    public ResponseEntity<Product> getProductById(@PathVariable @NotBlank String id) {
        log.info("Getting product with ID: {}", id);
        Optional<Product> product = productService.getProductById(id);
        return product.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new product
     */
    @PostMapping
    @Operation(summary = "Create new product", description = "Create a new product in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Product created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('PRODUCT_MANAGER')")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        log.info("Creating new product: {}", product.getName());
        Product createdProduct = productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    /**
     * Update an existing product
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Update an existing product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product updated successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('PRODUCT_MANAGER')")
    public ResponseEntity<Product> updateProduct(
            @PathVariable @NotBlank String id,
            @Valid @RequestBody Product product) {
        log.info("Updating product with ID: {}", id);
        try {
            Product updatedProduct = productService.updateProduct(id, product);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            log.error("Error updating product: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a product
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Delete a product from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable @NotBlank String id) {
        log.info("Deleting product with ID: {}", id);
        try {
            productService.deleteProduct(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting product: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Search products by name
     */
    @GetMapping("/search")
    @Operation(summary = "Search products", description = "Search products by name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @CircuitBreaker(name = "product-service", fallbackMethod = "searchProductsFallback")
    @RateLimiter(name = "product-service")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String name) {
        log.info("Searching products with name: {}", name);
        List<Product> products = productService.searchProducts(name);
        return ResponseEntity.ok(products);
    }

    /**
     * Get products by category
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "Get products by category", description = "Retrieve products filtered by category")
    @CircuitBreaker(name = "product-service", fallbackMethod = "getProductsByCategoryFallback")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        log.info("Getting products by category: {}", category);
        List<Product> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }

    /**
     * Get low stock products
     */
    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products", description = "Retrieve products with stock below threshold")
    @CircuitBreaker(name = "product-service", fallbackMethod = "getLowStockProductsFallback")
    public ResponseEntity<List<Product>> getLowStockProducts(
            @RequestParam(defaultValue = "10") Integer threshold) {
        log.info("Getting low stock products with threshold: {}", threshold);
        List<Product> products = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(products);
    }

    /**
     * Get products by price range
     */
    @GetMapping("/price-range")
    @Operation(summary = "Get products by price range", description = "Retrieve products within a price range")
    @CircuitBreaker(name = "product-service", fallbackMethod = "getProductsByPriceRangeFallback")
    public ResponseEntity<List<Product>> getProductsByPriceRange(
            @RequestParam @NotNull BigDecimal minPrice,
            @RequestParam @NotNull BigDecimal maxPrice) {
        log.info("Getting products by price range: {} - {}", minPrice, maxPrice);
        List<Product> products = productService.getProductsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }

    /**
     * Update stock quantity
     */
    @PutMapping("/{id}/stock")
    @Operation(summary = "Update product stock", description = "Update the stock quantity of a product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock updated successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Product> updateStock(
            @PathVariable @NotBlank String id,
            @RequestParam @NotNull Integer quantity) {
        log.info("Updating stock for product {} to {}", id, quantity);
        try {
            Product updatedProduct = productService.updateStock(id, quantity);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            log.error("Error updating stock: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reduce stock quantity
     */
    @PutMapping("/{id}/reduce-stock")
    @Operation(summary = "Reduce product stock", description = "Reduce the stock quantity of a product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock reduced successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "400", description = "Insufficient stock"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Product> reduceStock(
            @PathVariable @NotBlank String id,
            @RequestParam @NotNull Integer quantity) {
        log.info("Reducing stock for product {} by {}", id, quantity);
        try {
            Product updatedProduct = productService.reduceStock(id, quantity);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            log.error("Error reducing stock: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get product by SKU
     */
    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU", description = "Retrieve a product by its SKU")
    @CircuitBreaker(name = "product-service", fallbackMethod = "getProductBySkuFallback")
    public ResponseEntity<Product> getProductBySku(@PathVariable String sku) {
        log.info("Getting product by SKU: {}", sku);
        Optional<Product> product = productService.getProductBySku(sku);
        return product.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get product statistics
     */
    @GetMapping("/statistics")
    @Operation(summary = "Get product statistics", description = "Get statistics about products")
    @CircuitBreaker(name = "product-service", fallbackMethod = "getProductStatisticsFallback")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<ProductService.ProductStatistics> getProductStatistics() {
        log.info("Getting product statistics");
        ProductService.ProductStatistics statistics = productService.getProductStatistics();
        return ResponseEntity.ok(statistics);
    }

    // Fallback methods for circuit breaker
    public ResponseEntity<Page<Product>> getAllProductsFallback(Pageable pageable, Exception ex) {
        log.error("Fallback method called for getAllProducts", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Product>> getAllProductsListFallback(Exception ex) {
        log.error("Fallback method called for getAllProductsList", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<Product> getProductByIdFallback(String id, Exception ex) {
        log.error("Fallback method called for getProductById", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Product>> searchProductsFallback(String name, Exception ex) {
        log.error("Fallback method called for searchProducts", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Product>> getProductsByCategoryFallback(String category, Exception ex) {
        log.error("Fallback method called for getProductsByCategory", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Product>> getLowStockProductsFallback(Integer threshold, Exception ex) {
        log.error("Fallback method called for getLowStockProducts", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Product>> getProductsByPriceRangeFallback(BigDecimal minPrice, BigDecimal maxPrice, Exception ex) {
        log.error("Fallback method called for getProductsByPriceRange", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<Product> getProductBySkuFallback(String sku, Exception ex) {
        log.error("Fallback method called for getProductBySku", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<ProductService.ProductStatistics> getProductStatisticsFallback(Exception ex) {
        log.error("Fallback method called for getProductStatistics", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}
