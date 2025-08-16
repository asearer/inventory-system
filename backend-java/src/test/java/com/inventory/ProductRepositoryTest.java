package com.inventory;

import com.inventory.model.Category;
import com.inventory.model.Product;
import com.inventory.model.Supplier;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    private Category category;
    private Supplier supplier;

    @BeforeEach
    void setup() {
        category = new Category();
        category.setName("Test Category");
        category.setDescription("Category for testing");
        category = categoryRepository.save(category);

        supplier = new Supplier();
        supplier.setName("Test Supplier");
        supplier = supplierRepository.save(supplier);
    }

    private Product createProduct(String sku, String name) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setUnitPrice(new BigDecimal("100.00"));
        product.setCostPrice(new BigDecimal("80.00"));
        product.setUnitOfMeasure("each");
        product.setReorderLevel(5);
        product.setReorderQuantity(10);
        product.setIsActive(true);
        return productRepository.save(product);
    }

    @Test
    @DisplayName("Should create and retrieve a product by ID")
    void testCreateAndFindById() {
        Product product = createProduct("SKU-TEST-1", "Test Product 1");
        Optional<Product> found = productRepository.findById(product.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getSku()).isEqualTo("SKU-TEST-1");
    }

    @Test
    @DisplayName("Should find product by SKU")
    void testFindBySku() {
        createProduct("SKU-TEST-2", "Test Product 2");
        Optional<Product> found = productRepository.findBySku("SKU-TEST-2");
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Product 2");
    }

    @Test
    @DisplayName("Should return empty for non-existent SKU")
    void testFindBySkuNotFound() {
        Optional<Product> found = productRepository.findBySku("NON-EXISTENT-SKU");
        assertThat(found).isNotPresent();
    }

    @Test
    @DisplayName("Should update product fields")
    void testUpdateProduct() {
        Product product = createProduct("SKU-TEST-3", "Test Product 3");
        product.setName("Updated Name");
        product.setUnitPrice(new BigDecimal("120.00"));
        productRepository.save(product);

        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Updated Name");
        assertThat(updated.getUnitPrice()).isEqualByComparingTo("120.00");
    }

    @Test
    @DisplayName("Should soft delete a product")
    void testSoftDeleteProduct() {
        Product product = createProduct("SKU-TEST-4", "Test Product 4");
        int affected = productRepository.softDeleteById(product.getId());
        assertThat(affected).isEqualTo(1);

        Optional<Product> found = productRepository.findById(product.getId());
        assertThat(found).isNotPresent();

        // Should not be returned in findByIsActiveTrue
        List<Product> activeProducts = productRepository.findByIsActiveTrue();
        assertThat(activeProducts).noneMatch(p -> p.getId().equals(product.getId()));
    }

    @Test
    @DisplayName("Should not allow duplicate SKU")
    void testDuplicateSku() {
        createProduct("SKU-DUPLICATE", "Product 1");
        Product duplicate = new Product();
        duplicate.setSku("SKU-DUPLICATE");
        duplicate.setName("Product 2");
        duplicate.setCategory(category);
        duplicate.setSupplier(supplier);
        duplicate.setUnitPrice(new BigDecimal("50.00"));
        duplicate.setCostPrice(new BigDecimal("40.00"));
        duplicate.setUnitOfMeasure("each");
        duplicate.setReorderLevel(2);
        duplicate.setReorderQuantity(5);
        duplicate.setIsActive(true);

        assertThatThrownBy(() -> productRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Should find products by category")
    void testFindByCategory() {
        createProduct("SKU-CAT-1", "Cat Product 1");
        createProduct("SKU-CAT-2", "Cat Product 2");
        List<Product> products = productRepository.findByCategoryIdAndIsActiveTrue(category.getId());
        assertThat(products).hasSizeGreaterThanOrEqualTo(2);
        assertThat(products).allMatch(p -> p.getCategory().getId().equals(category.getId()));
    }

    @Test
    @DisplayName("Should find products by supplier")
    void testFindBySupplier() {
        createProduct("SKU-SUP-1", "Sup Product 1");
        List<Product> products = productRepository.findBySupplierIdAndIsActiveTrue(supplier.getId());
        assertThat(products).isNotEmpty();
        assertThat(products).allMatch(p -> p.getSupplier().getId().equals(supplier.getId()));
    }

    @Test
    @DisplayName("Should search products by name, SKU, or description")
    void testSearchProducts() {
        createProduct("SKU-SEARCH-1", "Alpha Product");
        createProduct("SKU-SEARCH-2", "Beta Product");
        createProduct("SKU-SEARCH-3", "Gamma Product");

        var page = productRepository.searchProducts("Alpha", org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(page.getContent()).anyMatch(p -> p.getName().contains("Alpha"));

        var pageSku = productRepository.searchProducts("SKU-SEARCH-2", org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(pageSku.getContent()).anyMatch(p -> p.getSku().equals("SKU-SEARCH-2"));
    }

    @Test
    @DisplayName("Should find products with low stock (edge case: no inventory)")
    void testFindProductsWithLowStock_NoInventory() {
        Product product = createProduct("SKU-NOINV", "No Inventory Product");
        // No inventory items associated
        List<Product> lowStock = productRepository.findProductsWithLowStock();
        // Should not include products with no inventory
        assertThat(lowStock).noneMatch(p -> p.getId().equals(product.getId()));
    }

    @Test
    @DisplayName("Should find products by price range")
    void testFindByUnitPriceBetween() {
        createProduct("SKU-PRICE-1", "Cheap Product").setUnitPrice(new BigDecimal("10.00"));
        createProduct("SKU-PRICE-2", "Expensive Product").setUnitPrice(new BigDecimal("1000.00"));

        List<Product> products = productRepository.findByUnitPriceBetweenAndIsActiveTrue(new BigDecimal("5.00"), new BigDecimal("20.00"));
        assertThat(products).anyMatch(p -> p.getSku().equals("SKU-PRICE-1"));
        assertThat(products).noneMatch(p -> p.getSku().equals("SKU-PRICE-2"));
    }

    @Test
    @DisplayName("Should check SKU existence and uniqueness")
    void testExistsBySkuAndIdNot() {
        Product product = createProduct("SKU-UNIQUE", "Unique Product");
        boolean exists = productRepository.existsBySkuAndIdNot("SKU-UNIQUE", UUID.randomUUID());
        assertThat(exists).isTrue();

        boolean notExists = productRepository.existsBySkuAndIdNot("NON-EXISTENT", product.getId());
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Should find products without inventory")
    void testFindProductsWithoutInventory() {
        Product product = createProduct("SKU-WITHOUT-INV", "No Inventory Product");
        List<Product> products = productRepository.findProductsWithoutInventory();
        assertThat(products).anyMatch(p -> p.getId().equals(product.getId()));
    }

    @Test
    @DisplayName("Should return empty when no products exist")
    void testNoProducts() {
        productRepository.deleteAll();
        List<Product> products = productRepository.findByIsActiveTrue();
        assertThat(products).isEmpty();
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should not allow null SKU")
        void testNullSku() {
            Product product = new Product();
            product.setName("Null SKU Product");
            product.setCategory(category);
            product.setSupplier(supplier);
            product.setUnitPrice(new BigDecimal("10.00"));
            product.setCostPrice(new BigDecimal("5.00"));
            product.setUnitOfMeasure("each");
            product.setReorderLevel(1);
            product.setReorderQuantity(1);
            product.setIsActive(true);

            assertThatThrownBy(() -> productRepository.saveAndFlush(product))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Should not allow negative price")
        void testNegativePrice() {
            Product product = new Product();
            product.setSku("NEG-PRICE");
            product.setName("Negative Price Product");
            product.setCategory(category);
            product.setSupplier(supplier);
            product.setUnitPrice(new BigDecimal("-10.00"));
            product.setCostPrice(new BigDecimal("-5.00"));
            product.setUnitOfMeasure("each");
            product.setReorderLevel(1);
            product.setReorderQuantity(1);
            product.setIsActive(true);

            assertThatThrownBy(() -> productRepository.saveAndFlush(product))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }
}
