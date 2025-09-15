package com.springai.inventory.service;

import com.springai.inventory.model.Inventory;
import com.springai.inventory.repository.InventoryRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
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
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final MeterRegistry meterRegistry;
    
    private final Timer inventoryQueryTimer = Timer.builder("inventory.query.time")
            .description("Time taken to query inventory")
            .register(meterRegistry);
    
    private final Counter inventoryUpdatedCounter = Counter.builder("inventory.updated")
            .description("Number of inventory updates")
            .register(meterRegistry);

    /**
     * Get all inventory items with pagination
     */
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getAllInventoryFallback")
    @Retry(name = "inventory-service")
    @Cacheable(value = "inventory", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<Inventory> getAllInventory(Pageable pageable) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            log.info("Fetching all inventory with pagination: {}", pageable);
            Page<Inventory> inventory = inventoryRepository.findAll(pageable);
            log.info("Successfully fetched {} inventory items", inventory.getTotalElements());
            return inventory;
        } finally {
            sample.stop(inventoryQueryTimer);
        }
    }

    /**
     * Get all inventory items without pagination
     */
    @Cacheable(value = "inventory", key = "'all_items'")
    public List<Inventory> getAllInventory() {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            log.info("Fetching all inventory items");
            List<Inventory> inventory = inventoryRepository.findAll();
            log.info("Successfully fetched {} inventory items", inventory.size());
            return inventory;
        } finally {
            sample.stop(inventoryQueryTimer);
        }
    }

    /**
     * Get inventory item by ID
     */
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getInventoryByIdFallback")
    @Retry(name = "inventory-service")
    @Cacheable(value = "inventory", key = "'item_' + #id")
    public Optional<Inventory> getInventoryById(Long id) {
        log.info("Fetching inventory item with ID: {}", id);
        return inventoryRepository.findById(id);
    }

    /**
     * Create a new inventory item
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public Inventory createInventoryItem(Inventory inventory) {
        log.info("Creating new inventory item for product: {}", inventory.getProductName());
        
        // Validate business rules
        validateInventoryItem(inventory);
        
        // Calculate initial values
        inventory.calculateAvailableQuantity();
        inventory.calculateTotalValue();
        
        Inventory savedInventory = inventoryRepository.save(inventory);
        inventoryUpdatedCounter.increment();
        
        log.info("Successfully created inventory item with ID: {}", savedInventory.getId());
        return savedInventory;
    }

    /**
     * Update an existing inventory item
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public Inventory updateInventoryItem(Long id, Inventory inventoryDetails) {
        log.info("Updating inventory item with ID: {}", id);
        
        return inventoryRepository.findById(id)
                .map(existingInventory -> {
                    // Update fields
                    existingInventory.setProductId(inventoryDetails.getProductId());
                    existingInventory.setProductName(inventoryDetails.getProductName());
                    existingInventory.setQuantity(inventoryDetails.getQuantity());
                    existingInventory.setReservedQuantity(inventoryDetails.getReservedQuantity());
                    existingInventory.setWarehouseLocation(inventoryDetails.getWarehouseLocation());
                    existingInventory.setBinLocation(inventoryDetails.getBinLocation());
                    existingInventory.setUnitCost(inventoryDetails.getUnitCost());
                    existingInventory.setReorderPoint(inventoryDetails.getReorderPoint());
                    existingInventory.setMaxStockLevel(inventoryDetails.getMaxStockLevel());
                    existingInventory.setSupplierName(inventoryDetails.getSupplierName());
                    existingInventory.setBatchNumber(inventoryDetails.getBatchNumber());
                    existingInventory.setExpiryDate(inventoryDetails.getExpiryDate());
                    existingInventory.setIsActive(inventoryDetails.getIsActive());
                    
                    // Recalculate values
                    existingInventory.calculateAvailableQuantity();
                    existingInventory.calculateTotalValue();
                    
                    Inventory updatedInventory = inventoryRepository.save(existingInventory);
                    inventoryUpdatedCounter.increment();
                    log.info("Successfully updated inventory item with ID: {}", id);
                    return updatedInventory;
                })
                .orElseThrow(() -> new RuntimeException("Inventory item not found with ID: " + id));
    }

    /**
     * Delete an inventory item
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public void deleteInventoryItem(Long id) {
        log.info("Deleting inventory item with ID: {}", id);
        
        if (inventoryRepository.existsById(id)) {
            inventoryRepository.deleteById(id);
            log.info("Successfully deleted inventory item with ID: {}", id);
        } else {
            throw new RuntimeException("Inventory item not found with ID: " + id);
        }
    }

    /**
     * Get inventory by product ID
     */
    @Cacheable(value = "inventory", key = "'product_' + #productId")
    public List<Inventory> getInventoryByProductId(Long productId) {
        log.info("Fetching inventory for product ID: {}", productId);
        return inventoryRepository.findByProductId(productId);
    }

    /**
     * Get low stock items
     */
    @Cacheable(value = "inventory", key = "'low_stock'")
    public List<Inventory> getLowStockItems() {
        log.info("Fetching low stock items");
        return inventoryRepository.findLowStockItems();
    }

    /**
     * Get items needing restocking
     */
    @Cacheable(value = "inventory", key = "'needs_restocking'")
    public List<Inventory> getItemsNeedingRestocking() {
        log.info("Fetching items that need restocking");
        return inventoryRepository.findItemsNeedingRestocking();
    }

    /**
     * Update stock quantity
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public Inventory updateStock(Long inventoryId, Integer newQuantity) {
        log.info("Updating stock for inventory item {} to {}", inventoryId, newQuantity);
        
        return inventoryRepository.findById(inventoryId)
                .map(inventory -> {
                    inventory.setQuantity(newQuantity);
                    inventory.calculateAvailableQuantity();
                    inventory.calculateTotalValue();
                    inventory.setLastRestocked(LocalDateTime.now());
                    
                    Inventory updatedInventory = inventoryRepository.save(inventory);
                    inventoryUpdatedCounter.increment();
                    log.info("Successfully updated stock for inventory item {}", inventoryId);
                    return updatedInventory;
                })
                .orElseThrow(() -> new RuntimeException("Inventory item not found with ID: " + inventoryId));
    }

    /**
     * Reserve inventory
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public Inventory reserveInventory(Long inventoryId, Integer quantityToReserve) {
        log.info("Reserving {} units from inventory item {}", quantityToReserve, inventoryId);
        
        return inventoryRepository.findById(inventoryId)
                .map(inventory -> {
                    inventory.reserveQuantity(quantityToReserve);
                    Inventory updatedInventory = inventoryRepository.save(inventory);
                    inventoryUpdatedCounter.increment();
                    log.info("Successfully reserved {} units from inventory item {}", quantityToReserve, inventoryId);
                    return updatedInventory;
                })
                .orElseThrow(() -> new RuntimeException("Inventory item not found with ID: " + inventoryId));
    }

    /**
     * Release reservation
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public Inventory releaseReservation(Long inventoryId, Integer quantityToRelease) {
        log.info("Releasing {} units reservation from inventory item {}", quantityToRelease, inventoryId);
        
        return inventoryRepository.findById(inventoryId)
                .map(inventory -> {
                    inventory.releaseReservation(quantityToRelease);
                    Inventory updatedInventory = inventoryRepository.save(inventory);
                    inventoryUpdatedCounter.increment();
                    log.info("Successfully released {} units reservation from inventory item {}", quantityToRelease, inventoryId);
                    return updatedInventory;
                })
                .orElseThrow(() -> new RuntimeException("Inventory item not found with ID: " + inventoryId));
    }

    /**
     * Consume inventory
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public Inventory consumeInventory(Long inventoryId, Integer quantityToConsume) {
        log.info("Consuming {} units from inventory item {}", quantityToConsume, inventoryId);
        
        return inventoryRepository.findById(inventoryId)
                .map(inventory -> {
                    inventory.consumeInventory(quantityToConsume);
                    Inventory updatedInventory = inventoryRepository.save(inventory);
                    inventoryUpdatedCounter.increment();
                    log.info("Successfully consumed {} units from inventory item {}", quantityToConsume, inventoryId);
                    return updatedInventory;
                })
                .orElseThrow(() -> new RuntimeException("Inventory item not found with ID: " + inventoryId));
    }

    /**
     * Add stock
     */
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public Inventory addStock(Long inventoryId, Integer quantityToAdd) {
        log.info("Adding {} units to inventory item {}", quantityToAdd, inventoryId);
        
        return inventoryRepository.findById(inventoryId)
                .map(inventory -> {
                    inventory.addStock(quantityToAdd);
                    Inventory updatedInventory = inventoryRepository.save(inventory);
                    inventoryUpdatedCounter.increment();
                    log.info("Successfully added {} units to inventory item {}", quantityToAdd, inventoryId);
                    return updatedInventory;
                })
                .orElseThrow(() -> new RuntimeException("Inventory item not found with ID: " + inventoryId));
    }

    /**
     * Get inventory statistics
     */
    @Cacheable(value = "inventory", key = "'statistics'")
    public InventoryStatistics getInventoryStatistics() {
        log.info("Calculating inventory statistics");
        
        long totalItems = inventoryRepository.count();
        long lowStockCount = inventoryRepository.countLowStockItems();
        Double totalValue = inventoryRepository.getTotalInventoryValue();
        
        return InventoryStatistics.builder()
                .totalItems(totalItems)
                .lowStockCount(lowStockCount)
                .totalValue(totalValue != null ? BigDecimal.valueOf(totalValue) : BigDecimal.ZERO)
                .build();
    }

    /**
     * Get inventory forecast
     */
    @Cacheable(value = "inventory", key = "'forecast'")
    public List<InventoryForecast> getInventoryForecast() {
        log.info("Generating inventory forecast");
        
        List<Inventory> lowStockItems = getLowStockItems();
        return lowStockItems.stream()
                .map(item -> InventoryForecast.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .currentStock(item.getAvailableQuantity())
                        .predictedDemand(item.getReorderPoint() * 2) // Simple prediction
                        .recommendedStock(item.getMaxStockLevel() != null ? item.getMaxStockLevel() : item.getReorderPoint() * 3)
                        .build())
                .toList();
    }

    // Fallback methods for circuit breaker
    public Page<Inventory> getAllInventoryFallback(Pageable pageable, Exception ex) {
        log.error("Fallback method called for getAllInventory", ex);
        return Page.empty();
    }

    public Optional<Inventory> getInventoryByIdFallback(Long id, Exception ex) {
        log.error("Fallback method called for getInventoryById", ex);
        return Optional.empty();
    }

    // Private helper methods
    private void validateInventoryItem(Inventory inventory) {
        if (inventory.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        
        if (inventory.getProductName() == null || inventory.getProductName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        
        if (inventory.getQuantity() == null || inventory.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        
        if (inventory.getReservedQuantity() != null && inventory.getReservedQuantity() < 0) {
            throw new IllegalArgumentException("Reserved quantity cannot be negative");
        }
        
        if (inventory.getQuantity() != null && inventory.getReservedQuantity() != null && 
            inventory.getReservedQuantity() > inventory.getQuantity()) {
            throw new IllegalArgumentException("Reserved quantity cannot exceed total quantity");
        }
    }

    // Inner classes for statistics and forecast
    @lombok.Data
    @lombok.Builder
    public static class InventoryStatistics {
        private long totalItems;
        private long lowStockCount;
        private BigDecimal totalValue;
    }

    @lombok.Data
    @lombok.Builder
    public static class InventoryForecast {
        private Long productId;
        private String productName;
        private Integer currentStock;
        private Integer predictedDemand;
        private Integer recommendedStock;
    }
}
