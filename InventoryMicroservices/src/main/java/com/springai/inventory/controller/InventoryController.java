package com.springai.inventory.controller;

import com.springai.inventory.model.Inventory;
import com.springai.inventory.service.InventoryService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory Management", description = "APIs for managing inventory with H2/PostgreSQL and Redis")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryService inventoryService = new InventoryService();

    /**
     * Get all inventory items with pagination
     */
    @GetMapping
    @Operation(summary = "Get all inventory items", description = "Retrieve all inventory items with pagination support")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory items retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getAllInventoryFallback")
    @RateLimiter(name = "inventory-service")
    @Bulkhead(name = "inventory-service")
    public ResponseEntity<Page<Inventory>> getAllInventory(
            @PageableDefault(size = 20, sort = "productName") Pageable pageable) {
        log.info("Getting all inventory items with pagination: {}", pageable);
        Page<Inventory> inventory = inventoryService.getAllInventory(pageable);
        return ResponseEntity.ok(inventory);
    }

    /**
     * Get all inventory items without pagination
     */
    @GetMapping("/all")
    @Operation(summary = "Get all inventory items (no pagination)", description = "Retrieve all inventory items without pagination")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getAllInventoryListFallback")
    @RateLimiter(name = "inventory-service")
    public ResponseEntity<List<Inventory>> getAllInventoryList() {
        log.info("Getting all inventory items without pagination");
        List<Inventory> inventory = inventoryService.getAllInventory();
        return ResponseEntity.ok(inventory);
    }

    /**
     * Get inventory item by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get inventory item by ID", description = "Retrieve a specific inventory item by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory item found"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getInventoryByIdFallback")
    @Retry(name = "inventory-service")
    public ResponseEntity<Inventory> getInventoryById(@PathVariable @NotNull Long id) {
        log.info("Getting inventory item with ID: {}", id);
        Optional<Inventory> inventory = inventoryService.getInventoryById(id);
        return inventory.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new inventory item
     */
    @PostMapping
    @Operation(summary = "Create new inventory item", description = "Create a new inventory item in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Inventory item created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Inventory> createInventoryItem(@Valid @RequestBody Inventory inventory) {
        log.info("Creating new inventory item for product: {}", inventory.getProductName());
        Inventory createdInventory = inventoryService.createInventoryItem(inventory);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdInventory);
    }

    /**
     * Update an existing inventory item
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update inventory item", description = "Update an existing inventory item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory item updated successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Inventory> updateInventoryItem(
            @PathVariable @NotNull Long id,
            @Valid @RequestBody Inventory inventory) {
        log.info("Updating inventory item with ID: {}", id);
        try {
            Inventory updatedInventory = inventoryService.updateInventoryItem(id, inventory);
            return ResponseEntity.ok(updatedInventory);
        } catch (RuntimeException e) {
            log.error("Error updating inventory item: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete an inventory item
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete inventory item", description = "Delete an inventory item from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Inventory item deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteInventoryItem(@PathVariable @NotNull Long id) {
        log.info("Deleting inventory item with ID: {}", id);
        try {
            inventoryService.deleteInventoryItem(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting inventory item: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get inventory by product ID
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "Get inventory by product ID", description = "Retrieve inventory items for a specific product")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getInventoryByProductIdFallback")
    public ResponseEntity<List<Inventory>> getInventoryByProductId(@PathVariable Long productId) {
        log.info("Getting inventory for product ID: {}", productId);
        List<Inventory> inventory = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(inventory);
    }

    /**
     * Get low stock items
     */
    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock items", description = "Retrieve inventory items that are low in stock")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getLowStockItemsFallback")
    public ResponseEntity<List<Inventory>> getLowStockItems() {
        log.info("Getting low stock items");
        List<Inventory> lowStockItems = inventoryService.getLowStockItems();
        return ResponseEntity.ok(lowStockItems);
    }

    /**
     * Get items needing restocking
     */
    @GetMapping("/needs-restocking")
    @Operation(summary = "Get items needing restocking", description = "Retrieve inventory items that need to be restocked")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getItemsNeedingRestockingFallback")
    public ResponseEntity<List<Inventory>> getItemsNeedingRestocking() {
        log.info("Getting items that need restocking");
        List<Inventory> itemsNeedingRestocking = inventoryService.getItemsNeedingRestocking();
        return ResponseEntity.ok(itemsNeedingRestocking);
    }

    /**
     * Update stock quantity
     */
    @PutMapping("/{id}/stock")
    @Operation(summary = "Update inventory stock", description = "Update the stock quantity of an inventory item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock updated successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Inventory> updateStock(
            @PathVariable @NotNull Long id,
            @RequestParam @NotNull Integer quantity) {
        log.info("Updating stock for inventory item {} to {}", id, quantity);
        try {
            Inventory updatedInventory = inventoryService.updateStock(id, quantity);
            return ResponseEntity.ok(updatedInventory);
        } catch (RuntimeException e) {
            log.error("Error updating stock: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reserve inventory
     */
    @PutMapping("/{id}/reserve")
    @Operation(summary = "Reserve inventory", description = "Reserve a specific quantity of inventory")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory reserved successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "400", description = "Insufficient available quantity"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER') or hasRole('ORDER_MANAGER')")
    public ResponseEntity<Inventory> reserveInventory(
            @PathVariable @NotNull Long id,
            @RequestParam @NotNull Integer quantity) {
        log.info("Reserving {} units from inventory item {}", quantity, id);
        try {
            Inventory updatedInventory = inventoryService.reserveInventory(id, quantity);
            return ResponseEntity.ok(updatedInventory);
        } catch (RuntimeException e) {
            log.error("Error reserving inventory: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Release reservation
     */
    @PutMapping("/{id}/release")
    @Operation(summary = "Release inventory reservation", description = "Release a reservation on inventory")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation released successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "400", description = "Cannot release more than reserved"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER') or hasRole('ORDER_MANAGER')")
    public ResponseEntity<Inventory> releaseReservation(
            @PathVariable @NotNull Long id,
            @RequestParam @NotNull Integer quantity) {
        log.info("Releasing {} units reservation from inventory item {}", quantity, id);
        try {
            Inventory updatedInventory = inventoryService.releaseReservation(id, quantity);
            return ResponseEntity.ok(updatedInventory);
        } catch (RuntimeException e) {
            log.error("Error releasing reservation: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Consume inventory
     */
    @PutMapping("/{id}/consume")
    @Operation(summary = "Consume inventory", description = "Consume a specific quantity of inventory")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory consumed successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "400", description = "Insufficient inventory"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Inventory> consumeInventory(
            @PathVariable @NotNull Long id,
            @RequestParam @NotNull Integer quantity) {
        log.info("Consuming {} units from inventory item {}", quantity, id);
        try {
            Inventory updatedInventory = inventoryService.consumeInventory(id, quantity);
            return ResponseEntity.ok(updatedInventory);
        } catch (RuntimeException e) {
            log.error("Error consuming inventory: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Add stock
     */
    @PutMapping("/{id}/add-stock")
    @Operation(summary = "Add stock to inventory", description = "Add stock to an existing inventory item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock added successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<Inventory> addStock(
            @PathVariable @NotNull Long id,
            @RequestParam @NotNull Integer quantity) {
        log.info("Adding {} units to inventory item {}", quantity, id);
        try {
            Inventory updatedInventory = inventoryService.addStock(id, quantity);
            return ResponseEntity.ok(updatedInventory);
        } catch (RuntimeException e) {
            log.error("Error adding stock: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get inventory statistics
     */
    @GetMapping("/statistics")
    @Operation(summary = "Get inventory statistics", description = "Get statistics about inventory")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getInventoryStatisticsFallback")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<InventoryService.InventoryStatistics> getInventoryStatistics() {
        log.info("Getting inventory statistics");
        InventoryService.InventoryStatistics statistics = inventoryService.getInventoryStatistics();
        return ResponseEntity.ok(statistics);
    }

    /**
     * Get inventory forecast
     */
    @GetMapping("/forecast")
    @Operation(summary = "Get inventory forecast", description = "Get inventory forecast based on current stock levels")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "getInventoryForecastFallback")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public ResponseEntity<List<InventoryService.InventoryForecast>> getInventoryForecast() {
        log.info("Getting inventory forecast");
        List<InventoryService.InventoryForecast> forecast = inventoryService.getInventoryForecast();
        return ResponseEntity.ok(forecast);
    }

    // Fallback methods for circuit breaker
    public ResponseEntity<Page<Inventory>> getAllInventoryFallback(Pageable pageable, Exception ex) {
        log.error("Fallback method called for getAllInventory", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Inventory>> getAllInventoryListFallback(Exception ex) {
        log.error("Fallback method called for getAllInventoryList", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<Inventory> getInventoryByIdFallback(Long id, Exception ex) {
        log.error("Fallback method called for getInventoryById", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Inventory>> getInventoryByProductIdFallback(Long productId, Exception ex) {
        log.error("Fallback method called for getInventoryByProductId", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Inventory>> getLowStockItemsFallback(Exception ex) {
        log.error("Fallback method called for getLowStockItems", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<Inventory>> getItemsNeedingRestockingFallback(Exception ex) {
        log.error("Fallback method called for getItemsNeedingRestocking", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<InventoryService.InventoryStatistics> getInventoryStatisticsFallback(Exception ex) {
        log.error("Fallback method called for getInventoryStatistics", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    public ResponseEntity<List<InventoryService.InventoryForecast>> getInventoryForecastFallback(Exception ex) {
        log.error("Fallback method called for getInventoryForecast", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}
