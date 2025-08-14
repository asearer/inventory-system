package com.inventory.repository;

import com.inventory.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    /**
     * Find a product by its SKU
     */
    Optional<Product> findBySku(String sku);

    /**
     * Check if a product with the given SKU exists
     */
    boolean existsBySku(String sku);

    /**
     * Check if a product with the given SKU exists, excluding a specific product ID
     */
    boolean existsBySkuAndIdNot(String sku, UUID id);

    /**
     * Find all active products
     */
    List<Product> findByIsActiveTrue();

    /**
     * Find all active products with pagination
     */
    Page<Product> findByIsActiveTrue(Pageable pageable);

    /**
     * Find products by category
     */
    List<Product> findByCategoryIdAndIsActiveTrue(UUID categoryId);

    /**
     * Find products by supplier
     */
    List<Product> findBySupplierIdAndIsActiveTrue(UUID supplierId);

    /**
     * Search products by name, SKU, or description
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Product> searchProducts(@Param("query") String query, Pageable pageable);

    /**
     * Advanced search with multiple criteria
     */
    @Query("SELECT p FROM Product p LEFT JOIN p.category c LEFT JOIN p.supplier s WHERE p.isActive = true AND " +
           "(:query IS NULL OR " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:supplierId IS NULL OR p.supplier.id = :supplierId) AND " +
           "(:minPrice IS NULL OR p.unitPrice >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.unitPrice <= :maxPrice)")
    Page<Product> findProductsWithCriteria(
        @Param("query") String query,
        @Param("categoryId") UUID categoryId,
        @Param("supplierId") UUID supplierId,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        Pageable pageable
    );

    /**
     * Find products with low stock levels
     */
    @Query("SELECT DISTINCT p FROM Product p " +
           "JOIN p.inventoryItems i " +
           "WHERE p.isActive = true AND i.quantityAvailable <= p.reorderLevel")
    List<Product> findProductsWithLowStock();

    /**
     * Find products with low stock levels with pagination
     */
    @Query("SELECT DISTINCT p FROM Product p " +
           "JOIN p.inventoryItems i " +
           "WHERE p.isActive = true AND i.quantityAvailable <= p.reorderLevel")
    Page<Product> findProductsWithLowStock(Pageable pageable);

    /**
     * Find products by price range
     */
    List<Product> findByUnitPriceBetweenAndIsActiveTrue(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Find products by unit of measure
     */
    List<Product> findByUnitOfMeasureAndIsActiveTrue(String unitOfMeasure);

    /**
     * Find products by barcode
     */
    Optional<Product> findByBarcodeAndIsActiveTrue(String barcode);

    /**
     * Get product count by category
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId AND p.isActive = true")
    Long countByCategoryId(@Param("categoryId") UUID categoryId);

    /**
     * Get product count by supplier
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.supplier.id = :supplierId AND p.isActive = true")
    Long countBySupplierId(@Param("supplierId") UUID supplierId);

    /**
     * Get products with inventory information
     */
    @Query("SELECT p FROM Product p " +
           "LEFT JOIN FETCH p.category " +
           "LEFT JOIN FETCH p.supplier " +
           "LEFT JOIN FETCH p.inventoryItems " +
           "WHERE p.isActive = true")
    List<Product> findAllWithInventory();

    /**
     * Get products with total inventory quantity
     */
    @Query("SELECT p, COALESCE(SUM(i.quantityOnHand), 0) as totalQuantity FROM Product p " +
           "LEFT JOIN p.inventoryItems i " +
           "WHERE p.isActive = true " +
           "GROUP BY p")
    List<Object[]> findProductsWithTotalQuantity();

    /**
     * Get products with inventory value
     */
    @Query("SELECT p, COALESCE(SUM(i.quantityOnHand * p.costPrice), 0) as inventoryValue FROM Product p " +
           "LEFT JOIN p.inventoryItems i " +
           "WHERE p.isActive = true " +
           "GROUP BY p")
    List<Object[]> findProductsWithInventoryValue();

    /**
     * Find products that need reordering
     */
    @Query("SELECT DISTINCT p FROM Product p " +
           "JOIN p.inventoryItems i " +
           "WHERE p.isActive = true AND i.quantityAvailable <= p.reorderLevel " +
           "ORDER BY i.quantityAvailable ASC")
    List<Product> findProductsNeedingReorder();

    /**
     * Find products by multiple SKUs
     */
    List<Product> findBySkuInAndIsActiveTrue(List<String> skus);

    /**
     * Find products by multiple IDs
     */
    List<Product> findByIdInAndIsActiveTrue(List<UUID> ids);

    /**
     * Get most expensive products
     */
    List<Product> findTop10ByIsActiveTrueOrderByUnitPriceDesc();

    /**
     * Get least expensive products
     */
    List<Product> findTop10ByIsActiveTrueOrderByUnitPriceAsc();

    /**
     * Find products created in the last N days
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND p.createdAt >= CURRENT_DATE - :days")
    List<Product> findProductsCreatedInLastDays(@Param("days") int days);

    /**
     * Find products updated in the last N days
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND p.updatedAt >= CURRENT_DATE - :days")
    List<Product> findProductsUpdatedInLastDays(@Param("days") int days);

    /**
     * Soft delete a product (set isActive to false)
     */
    @Modifying
    @Query("UPDATE Product p SET p.isActive = false WHERE p.id = :id")
    int softDeleteById(@Param("id") UUID id);

    /**
     * Bulk soft delete products
     */
    @Modifying
    @Query("UPDATE Product p SET p.isActive = false WHERE p.id IN :ids")
    int softDeleteByIds(@Param("ids") List<UUID> ids);

    /**
     * Restore a soft-deleted product
     */
    @Modifying
    @Query("UPDATE Product p SET p.isActive = true WHERE p.id = :id")
    int restoreById(@Param("id") UUID id);

    /**
     * Update product reorder levels in bulk
     */
    @Modifying
    @Query("UPDATE Product p SET p.reorderLevel = :reorderLevel WHERE p.category.id = :categoryId")
    int updateReorderLevelByCategory(@Param("categoryId") UUID categoryId, @Param("reorderLevel") Integer reorderLevel);

    /**
     * Find products with no inventory items
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND p.inventoryItems IS EMPTY")
    List<Product> findProductsWithoutInventory();

    /**
     * Find products with inventory across multiple locations
     */
    @Query("SELECT DISTINCT p FROM Product p " +
           "JOIN p.inventoryItems i " +
           "WHERE p.isActive = true " +
           "GROUP BY p " +
           "HAVING COUNT(DISTINCT i.location) > 1")
    List<Product> findProductsInMultipleLocations();

    /**
     * Get product statistics
     */
    @Query("SELECT " +
           "COUNT(p) as totalProducts, " +
           "AVG(p.unitPrice) as avgPrice, " +
           "MIN(p.unitPrice) as minPrice, " +
           "MAX(p.unitPrice) as maxPrice " +
           "FROM Product p WHERE p.isActive = true")
    Object[] getProductStatistics();

    /**
     * Find products with margin above percentage
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND " +
           "((p.unitPrice - p.costPrice) / p.costPrice * 100) > :marginPercentage")
    List<Product> findProductsWithMarginAbove(@Param("marginPercentage") BigDecimal marginPercentage);

    /**
     * Find duplicate products by name (case-insensitive)
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND " +
           "LOWER(p.name) IN (SELECT LOWER(p2.name) FROM Product p2 WHERE p2.isActive = true " +
           "GROUP BY LOWER(p2.name) HAVING COUNT(p2) > 1) " +
           "ORDER BY LOWER(p.name)")
    List<Product> findDuplicateProductsByName();
}
