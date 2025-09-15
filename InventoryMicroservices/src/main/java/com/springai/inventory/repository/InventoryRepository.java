package com.springai.inventory.repository;

import com.springai.inventory.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    /**
     * Find inventory by product ID
     */
    List<Inventory> findByProductId(Long productId);

    /**
     * Find inventory by product name
     */
    List<Inventory> findByProductNameContainingIgnoreCase(String productName);

    /**
     * Find low stock inventory items
     */
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity <= i.reorderPoint AND i.isActive = true")
    List<Inventory> findLowStockItems();

    /**
     * Find inventory items by warehouse location
     */
    List<Inventory> findByWarehouseLocation(String warehouseLocation);

    /**
     * Find active inventory items
     */
    List<Inventory> findByIsActiveTrue();

    /**
     * Find inventory items that need restocking
     */
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity <= i.reorderPoint AND i.isActive = true")
    List<Inventory> findItemsNeedingRestocking();

    /**
     * Find inventory by supplier
     */
    List<Inventory> findBySupplierName(String supplierName);

    /**
     * Find inventory items with expiry date approaching
     */
    @Query("SELECT i FROM Inventory i WHERE i.expiryDate <= :expiryThreshold AND i.isActive = true")
    List<Inventory> findItemsExpiringSoon(@Param("expiryThreshold") LocalDateTime expiryThreshold);

    /**
     * Find inventory items by batch number
     */
    Optional<Inventory> findByBatchNumber(String batchNumber);

    /**
     * Find inventory items with zero stock
     */
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity = 0 AND i.isActive = true")
    List<Inventory> findOutOfStockItems();

    /**
     * Find inventory items with stock above threshold
     */
    @Query("SELECT i FROM Inventory i WHERE i.availableQuantity > :threshold AND i.isActive = true")
    List<Inventory> findItemsWithStockAbove(@Param("threshold") Integer threshold);

    /**
     * Count inventory items by product ID
     */
    long countByProductId(Long productId);

    /**
     * Count low stock items
     */
    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.availableQuantity <= i.reorderPoint AND i.isActive = true")
    long countLowStockItems();

    /**
     * Find inventory items by cost range
     */
    @Query("SELECT i FROM Inventory i WHERE i.unitCost BETWEEN :minCost AND :maxCost AND i.isActive = true")
    List<Inventory> findByCostRange(@Param("minCost") Double minCost, @Param("maxCost") Double maxCost);

    /**
     * Find inventory items by total value range
     */
    @Query("SELECT i FROM Inventory i WHERE i.totalValue BETWEEN :minValue AND :maxValue AND i.isActive = true")
    List<Inventory> findByValueRange(@Param("minValue") Double minValue, @Param("maxValue") Double maxValue);

    /**
     * Get total inventory value
     */
    @Query("SELECT SUM(i.totalValue) FROM Inventory i WHERE i.isActive = true")
    Double getTotalInventoryValue();

    /**
     * Get total quantity by product ID
     */
    @Query("SELECT SUM(i.quantity) FROM Inventory i WHERE i.productId = :productId AND i.isActive = true")
    Integer getTotalQuantityByProductId(@Param("productId") Long productId);

    /**
     * Get available quantity by product ID
     */
    @Query("SELECT SUM(i.availableQuantity) FROM Inventory i WHERE i.productId = :productId AND i.isActive = true")
    Integer getAvailableQuantityByProductId(@Param("productId") Long productId);

    /**
     * Find inventory items that haven't been restocked recently
     */
    @Query("SELECT i FROM Inventory i WHERE i.lastRestocked < :threshold OR i.lastRestocked IS NULL")
    List<Inventory> findItemsNotRestockedRecently(@Param("threshold") LocalDateTime threshold);

    /**
     * Find inventory items by multiple product IDs
     */
    @Query("SELECT i FROM Inventory i WHERE i.productId IN :productIds AND i.isActive = true")
    List<Inventory> findByProductIdIn(@Param("productIds") List<Long> productIds);
}
