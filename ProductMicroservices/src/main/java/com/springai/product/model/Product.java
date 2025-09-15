package com.springai.product.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "products")
@CompoundIndex(def = "{'name': 1, 'category': 1}")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Product entity representing a product in the catalog")
public class Product {

    @Id
    @Schema(description = "Unique identifier for the product", example = "507f1f77bcf86cd799439011")
    private String id;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    @Indexed(unique = true)
    @Schema(description = "Name of the product", example = "MacBook Pro 16-inch")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Schema(description = "Detailed description of the product", example = "Apple MacBook Pro with M2 chip")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Price must have at most 10 integer digits and 2 decimal places")
    @Schema(description = "Price of the product", example = "2499.99")
    private BigDecimal price;

    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category cannot exceed 50 characters")
    @Indexed
    @Schema(description = "Category of the product", example = "electronics")
    private String category;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    @Schema(description = "Current stock quantity", example = "50")
    private Integer stockQuantity;

    @Min(value = 0, message = "Minimum stock level cannot be negative")
    @Schema(description = "Minimum stock level for alerts", example = "10")
    private Integer minStockLevel;

    @DecimalMin(value = "0.0", message = "Weight cannot be negative")
    @Schema(description = "Weight of the product in kg", example = "2.1")
    private BigDecimal weight;

    @Size(max = 20, message = "SKU cannot exceed 20 characters")
    @Indexed(unique = true, sparse = true)
    @Schema(description = "Stock Keeping Unit identifier", example = "MBP16-001")
    private String sku;

    @Schema(description = "List of image URLs", example = "['https://example.com/image1.jpg', 'https://example.com/image2.jpg']")
    private List<String> imageUrls;

    @Schema(description = "List of tags for the product", example = "['laptop', 'apple', 'premium']")
    private List<String> tags;

    @Schema(description = "Whether the product is active", example = "true")
    private Boolean isActive = true;

    @CreatedDate
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    @Schema(description = "Date when the product was created", example = "2023-01-01T00:00:00.000Z")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    @Schema(description = "Date when the product was last modified", example = "2023-01-01T00:00:00.000Z")
    private LocalDateTime updatedAt;

    @Version
    @Schema(description = "Version for optimistic locking", example = "1")
    private Long version;

    // MongoDB lifecycle methods
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Business logic methods
    public boolean isLowStock() {
        return stockQuantity != null && minStockLevel != null && stockQuantity <= minStockLevel;
    }

    public boolean isOutOfStock() {
        return stockQuantity == null || stockQuantity <= 0;
    }

    public BigDecimal calculateTotalValue() {
        if (price != null && stockQuantity != null) {
            return price.multiply(BigDecimal.valueOf(stockQuantity));
        }
        return BigDecimal.ZERO;
    }

    public void reduceStock(int quantity) {
        if (stockQuantity != null && stockQuantity >= quantity) {
            stockQuantity -= quantity;
            updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalArgumentException("Insufficient stock");
        }
    }

    public void addStock(int quantity) {
        if (stockQuantity == null) {
            stockQuantity = 0;
        }
        stockQuantity += quantity;
        updatedAt = LocalDateTime.now();
    }
}