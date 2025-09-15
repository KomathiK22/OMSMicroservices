package com.springai.product.repository;

import com.springai.product.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    /**
     * Find products by category
     */
    List<Product> findByCategoryIgnoreCase(String category);

    /**
     * Find products by name containing (case insensitive)
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Find products with low stock
     */
    @Query("{ 'stockQuantity': { $lte: ?0 } }")
    List<Product> findLowStockProducts(Integer threshold);

    /**
     * Find active products only
     */
    List<Product> findByIsActiveTrue();

    /**
     * Find products by price range
     */
    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);

    /**
     * Find product by SKU
     */
    Optional<Product> findBySku(String sku);

    /**
     * Check if product exists by name
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Check if product exists by SKU
     */
    boolean existsBySku(String sku);

    /**
     * Find products by multiple categories
     */
    List<Product> findByCategoryIn(List<String> categories);

    /**
     * Find products with stock quantity greater than threshold
     */
    @Query("{ 'stockQuantity': { $gt: ?0 } }")
    List<Product> findProductsWithStockAbove(Integer threshold);

    /**
     * Count products by category
     */
    long countByCategoryIgnoreCase(String category);

    /**
     * Find products by tags containing
     */
    @Query("{ 'tags': { $in: [?0] } }")
    List<Product> findByTagsContaining(String tag);
}
