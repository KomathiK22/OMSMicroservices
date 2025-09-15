package com.springai.inventory.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    @NotNull(message = "Product ID is required")
    private Long productId;

    @Column(name = "product_name", nullable = false, length = 100)
    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name cannot exceed 100 characters")
    private String productName;

    @Column(name = "quantity", nullable = false)
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    @Column(name = "reserved_quantity", nullable = false)
    @Min(value = 0, message = "Reserved quantity cannot be negative")
    @Builder.Default
    private Integer reservedQuantity = 0;

    @Column(name = "available_quantity", nullable = false)
    @Min(value = 0, message = "Available quantity cannot be negative")
    @Builder.Default
    private Integer availableQuantity = 0;

    @Column(name = "warehouse_location", length = 50)
    @Size(max = 50, message = "Warehouse location cannot exceed 50 characters")
    private String warehouseLocation;

    @Column(name = "bin_location", length = 20)
    @Size(max = 20, message = "Bin location cannot exceed 20 characters")
    private String binLocation;

    @Column(name = "unit_cost", precision = 10, scale = 2)
    @DecimalMin(value = "0.0", message = "Unit cost cannot be negative")
    private BigDecimal unitCost;

    @Column(name = "total_value", precision = 12, scale = 2)
    @DecimalMin(value = "0.0", message = "Total value cannot be negative")
    private BigDecimal totalValue;

    @Column(name = "reorder_point")
    @Min(value = 0, message = "Reorder point cannot be negative")
    private Integer reorderPoint;

    @Column(name = "max_stock_level")
    @Min(value = 0, message = "Max stock level cannot be negative")
    private Integer maxStockLevel;

    @Column(name = "supplier_name", length = 100)
    @Size(max = 100, message = "Supplier name cannot exceed 100 characters")
    private String supplierName;

    @Column(name = "batch_number", length = 50)
    @Size(max = 50, message = "Batch number cannot exceed 50 characters")
    private String batchNumber;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "last_restocked")
    private LocalDateTime lastRestocked;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version")
    private Long version;

    // Business logic methods
    @PrePersist
    @PreUpdate
    public void calculateAvailableQuantity() {
        if (quantity != null && reservedQuantity != null) {
            availableQuantity = quantity - reservedQuantity;
            if (availableQuantity < 0) {
                availableQuantity = 0;
            }
        }
    }

    @PreUpdate
    public void calculateTotalValue() {
        if (unitCost != null && quantity != null) {
            totalValue = unitCost.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public boolean isLowStock() {
        return reorderPoint != null && availableQuantity != null && availableQuantity <= reorderPoint;
    }

    public boolean isOutOfStock() {
        return availableQuantity == null || availableQuantity <= 0;
    }

    public boolean needsRestocking() {
        return isLowStock() && isActive;
    }

    public void reserveQuantity(int quantityToReserve) {
        if (availableQuantity >= quantityToReserve) {
            reservedQuantity += quantityToReserve;
            calculateAvailableQuantity();
        } else {
            throw new IllegalArgumentException("Insufficient available quantity");
        }
    }

    public void releaseReservation(int quantityToRelease) {
        if (reservedQuantity >= quantityToRelease) {
            reservedQuantity -= quantityToRelease;
            calculateAvailableQuantity();
        } else {
            throw new IllegalArgumentException("Cannot release more than reserved quantity");
        }
    }

    public void consumeInventory(int quantityToConsume) {
        if (availableQuantity >= quantityToConsume) {
            quantity -= quantityToConsume;
            calculateAvailableQuantity();
            calculateTotalValue();
        } else {
            throw new IllegalArgumentException("Insufficient inventory");
        }
    }

    public void addStock(int quantityToAdd) {
        if (quantity == null) {
            quantity = 0;
        }
        quantity += quantityToAdd;
        calculateAvailableQuantity();
        calculateTotalValue();
        lastRestocked = LocalDateTime.now();
    }
}
