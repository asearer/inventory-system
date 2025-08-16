package com.inventory;

import com.inventory.dto.ProductCreateDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.dto.ProductUpdateDTO;
import com.inventory.dto.ProductSearchCriteriaDTO;
import com.inventory.exception.BusinessException;
import com.inventory.exception.EntityNotFoundException;
import com.inventory.mapper.ProductMapper;
import com.inventory.model.Category;
import com.inventory.model.Product;
import com.inventory.model.Supplier;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import com.inventory.service.ProductService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    private AutoCloseable closeable;

    private final UUID productId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final UUID supplierId = UUID.randomUUID();

    private Product product;
    private ProductCreateDTO createDTO;
    private ProductUpdateDTO updateDTO;
    private ProductResponseDTO responseDTO;
    private Category category;
    private Supplier supplier;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);

        product = new Product();
        product.setId(productId);
        product.setSku("SKU-001");
        product.setName("Test Product");
        product.setUnitPrice(new BigDecimal("100.00"));
        product.setCostPrice(new BigDecimal("80.00"));
        product.setUnitOfMeasure("each");
        product.setReorderLevel(10);
        product.setReorderQuantity(50);
        product.setIsActive(true);

        createDTO = new ProductCreateDTO();
        createDTO.setSku("SKU-001");
        createDTO.setName("Test Product");
        createDTO.setUnitPrice(new BigDecimal("100.00"));
        createDTO.setCostPrice(new BigDecimal("80.00"));
        createDTO.setUnitOfMeasure("each");
        createDTO.setReorderLevel(10);
        createDTO.setReorderQuantity(50);

        updateDTO = new ProductUpdateDTO();
        updateDTO.setSku("SKU-001");
        updateDTO.setName("Updated Product");
        updateDTO.setUnitPrice(new BigDecimal("120.00"));
        updateDTO.setCostPrice(new BigDecimal("90.00"));
        updateDTO.setUnitOfMeasure("kg");
        updateDTO.setReorderLevel(5);
        updateDTO.setReorderQuantity(20);

        responseDTO = new ProductResponseDTO();
        responseDTO.setId(productId);
        responseDTO.setSku("SKU-001");
        responseDTO.setName("Test Product");

        category = new Category();
        category.setId(categoryId);
        category.setName("Electronics");

        supplier = new Supplier();
        supplier.setId(supplierId);
        supplier.setName("Tech Corp");
    }

    @Test
    @DisplayName("getAllProducts returns paginated products")
    void getAllProducts_returnsPaginatedProducts() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findByIsActiveTrue(pageable)).thenReturn(page);
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        Page<ProductResponseDTO> result = productService.getAllProducts(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductById returns product if found")
    void getProductById_returnsProduct() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.getProductById(productId);

        assertThat(result.getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductById throws if not found")
    void getProductById_throwsIfNotFound() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(productId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    @DisplayName("getProductBySku returns product if found")
    void getProductBySku_returnsProduct() {
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.getProductBySku("SKU-001");

        assertThat(result.getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductBySku throws if not found")
    void getProductBySku_throwsIfNotFound() {
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductBySku("SKU-001"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    @Nested
    @DisplayName("createProduct")
    class CreateProductTests {
        @Test
        @DisplayName("creates product successfully")
        void createsProductSuccessfully() {
            when(productRepository.existsBySku("SKU-001")).thenReturn(false);
            when(productMapper.toEntity(createDTO)).thenReturn(product);
            when(productRepository.save(any(Product.class))).thenReturn(product);
            when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

            ProductResponseDTO result = productService.createProduct(createDTO);

            assertThat(result.getSku()).isEqualTo("SKU-001");
        }

        @Test
        @DisplayName("throws if SKU already exists")
        void throwsIfSkuExists() {
            when(productRepository.existsBySku("SKU-001")).thenReturn(true);

            assertThatThrownBy(() -> productService.createProduct(createDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already exists");
        }

        @Test
        @DisplayName("throws if unit price < cost price")
        void throwsIfUnitPriceLessThanCostPrice() {
            createDTO.setUnitPrice(new BigDecimal("50.00"));
            createDTO.setCostPrice(new BigDecimal("80.00"));
            when(productRepository.existsBySku("SKU-001")).thenReturn(false);

            assertThatThrownBy(() -> productService.createProduct(createDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Unit price cannot be less than cost price");
        }

        @Test
        @DisplayName("throws if invalid unit of measure")
        void throwsIfInvalidUnitOfMeasure() {
            createDTO.setUnitOfMeasure("invalid_unit");
            when(productRepository.existsBySku("SKU-001")).thenReturn(false);

            assertThatThrownBy(() -> productService.createProduct(createDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Invalid unit of measure");
        }

        @Test
        @DisplayName("throws if reorder quantity <= 0")
        void throwsIfReorderQuantityZeroOrNegative() {
            createDTO.setReorderQuantity(0);
            when(productRepository.existsBySku("SKU-001")).thenReturn(false);

            assertThatThrownBy(() -> productService.createProduct(createDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Reorder quantity must be positive");
        }

        @Test
        @DisplayName("throws if reorder level < 0")
        void throwsIfReorderLevelNegative() {
            createDTO.setReorderLevel(-1);
            when(productRepository.existsBySku("SKU-001")).thenReturn(false);

            assertThatThrownBy(() -> productService.createProduct(createDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Reorder level cannot be negative");
        }

        @Test
        @DisplayName("sets category and supplier if provided")
        void setsCategoryAndSupplierIfProvided() {
            createDTO.setCategoryId(categoryId);
            createDTO.setSupplierId(supplierId);

            when(productRepository.existsBySku("SKU-001")).thenReturn(false);
            when(productMapper.toEntity(createDTO)).thenReturn(product);
            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
            when(supplierRepository.findById(supplierId)).thenReturn(Optional.of(supplier));
            when(productRepository.save(any(Product.class))).thenReturn(product);
            when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

            ProductResponseDTO result = productService.createProduct(createDTO);

            assertThat(result.getSku()).isEqualTo("SKU-001");
        }

        @Test
        @DisplayName("throws if category not found")
        void throwsIfCategoryNotFound() {
            createDTO.setCategoryId(categoryId);
            when(productRepository.existsBySku("SKU-001")).thenReturn(false);
            when(productMapper.toEntity(createDTO)).thenReturn(product);
            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.createProduct(createDTO))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Category not found");
        }

        @Test
        @DisplayName("throws if supplier not found")
        void throwsIfSupplierNotFound() {
            createDTO.setSupplierId(supplierId);
            when(productRepository.existsBySku("SKU-001")).thenReturn(false);
            when(productMapper.toEntity(createDTO)).thenReturn(product);
            when(categoryRepository.findById(any())).thenReturn(Optional.of(category));
            when(supplierRepository.findById(supplierId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.createProduct(createDTO))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Supplier not found");
        }
    }

    @Nested
    @DisplayName("updateProduct")
    class UpdateProductTests {
        @Test
        @DisplayName("updates product successfully")
        void updatesProductSuccessfully() {
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productMapper.updateEntity(updateDTO, product)).then(invocation -> {
                product.setName(updateDTO.getName());
                product.setUnitPrice(updateDTO.getUnitPrice());
                product.setCostPrice(updateDTO.getCostPrice());
                product.setUnitOfMeasure(updateDTO.getUnitOfMeasure());
                product.setReorderLevel(updateDTO.getReorderLevel());
                product.setReorderQuantity(updateDTO.getReorderQuantity());
                return null;
            });
            when(productRepository.save(product)).thenReturn(product);
            when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

            ProductResponseDTO result = productService.updateProduct(productId, updateDTO);

            assertThat(result.getSku()).isEqualTo("SKU-001");
        }

        @Test
        @DisplayName("throws if product not found")
        void throwsIfProductNotFound() {
            when(productRepository.findById(productId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Product not found");
        }

        @Test
        @DisplayName("throws if SKU conflict")
        void throwsIfSkuConflict() {
            updateDTO.setSku("SKU-002");
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productService.isSkuAvailableForUpdate("SKU-002", productId)).thenReturn(false);

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already exists");
        }

        @Test
        @DisplayName("throws if unit price < cost price")
        void throwsIfUnitPriceLessThanCostPrice() {
            updateDTO.setUnitPrice(new BigDecimal("50.00"));
            updateDTO.setCostPrice(new BigDecimal("80.00"));
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productService.isSkuAvailableForUpdate(anyString(), any())).thenReturn(true);

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Unit price cannot be less than cost price");
        }

        @Test
        @DisplayName("throws if invalid unit of measure")
        void throwsIfInvalidUnitOfMeasure() {
            updateDTO.setUnitOfMeasure("invalid_unit");
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productService.isSkuAvailableForUpdate(anyString(), any())).thenReturn(true);

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Invalid unit of measure");
        }

        @Test
        @DisplayName("throws if reorder quantity <= 0")
        void throwsIfReorderQuantityZeroOrNegative() {
            updateDTO.setReorderQuantity(0);
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productService.isSkuAvailableForUpdate(anyString(), any())).thenReturn(true);

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Reorder quantity must be positive");
        }

        @Test
        @DisplayName("throws if reorder level < 0")
        void throwsIfReorderLevelNegative() {
            updateDTO.setReorderLevel(-1);
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productService.isSkuAvailableForUpdate(anyString(), any())).thenReturn(true);

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Reorder level cannot be negative");
        }

        @Test
        @DisplayName("throws if category not found")
        void throwsIfCategoryNotFound() {
            updateDTO.setCategoryId(categoryId);
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productService.isSkuAvailableForUpdate(anyString(), any())).thenReturn(true);
            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Category not found");
        }

        @Test
        @DisplayName("throws if supplier not found")
        void throwsIfSupplierNotFound() {
            updateDTO.setSupplierId(supplierId);
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productService.isSkuAvailableForUpdate(anyString(), any())).thenReturn(true);
            when(categoryRepository.findById(any())).thenReturn(Optional.of(category));
            when(supplierRepository.findById(supplierId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.updateProduct(productId, updateDTO))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Supplier not found");
        }
    }

    @Nested
    @DisplayName("deleteProduct")
    class DeleteProductTests {
        @Test
        @DisplayName("deletes product successfully if no inventory")
        void deletesProductSuccessfully() {
            product.setInventoryItems(new ArrayList<>());
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));
            when(productRepository.save(product)).thenReturn(product);

            assertThatCode(() -> productService.deleteProduct(productId)).doesNotThrowAnyException();
            assertThat(product.getIsActive()).isFalse();
        }

        @Test
        @DisplayName("throws if product not found")
        void throwsIfProductNotFound() {
            when(productRepository.findById(productId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.deleteProduct(productId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Product not found");
        }

        @Test
        @DisplayName("throws if product has inventory")
        void throwsIfProductHasInventory() {
            product.setInventoryItems(List.of(mock(com.inventory.model.Inventory.class)));
            when(productRepository.findById(productId)).thenReturn(Optional.of(product));

            assertThatThrownBy(() -> productService.deleteProduct(productId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot delete product with existing inventory");
        }
    }

    @Test
    @DisplayName("searchProducts returns paginated results")
    void searchProducts_returnsPaginatedResults() {
        ProductSearchCriteriaDTO criteria = ProductSearchCriteriaDTO.builder()
                .query("Test")
                .categoryId(categoryId)
                .supplierId(supplierId)
                .minPrice(new BigDecimal("50.00"))
                .maxPrice(new BigDecimal("200.00"))
                .build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findProductsWithCriteria(
                eq("Test"), eq(categoryId), eq(supplierId),
                eq(new BigDecimal("50.00")), eq(new BigDecimal("200.00")), eq(pageable)
        )).thenReturn(page);
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        Page<ProductResponseDTO> result = productService.searchProducts(criteria, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductsWithLowStock returns products")
    void getProductsWithLowStock_returnsProducts() {
        when(productRepository.findProductsWithLowStock()).thenReturn(List.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.getProductsWithLowStock();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductsByCategory returns products")
    void getProductsByCategory_returnsProducts() {
        when(productRepository.findByCategoryIdAndIsActiveTrue(categoryId)).thenReturn(List.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.getProductsByCategory(categoryId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductsBySupplier returns products")
    void getProductsBySupplier_returnsProducts() {
        when(productRepository.findBySupplierIdAndIsActiveTrue(supplierId)).thenReturn(List.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.getProductsBySupplier(supplierId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductsByPriceRange returns products")
    void getProductsByPriceRange_returnsProducts() {
        when(productRepository.findByUnitPriceBetweenAndIsActiveTrue(new BigDecimal("50.00"), new BigDecimal("200.00")))
                .thenReturn(List.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.getProductsByPriceRange(new BigDecimal("50.00"), new BigDecimal("200.00"));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductByBarcode returns product")
    void getProductByBarcode_returnsProduct() {
        when(productRepository.findByBarcodeAndIsActiveTrue("1234567890123")).thenReturn(Optional.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.getProductByBarcode("1234567890123");

        assertThat(result.getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductByBarcode throws if not found")
    void getProductByBarcode_throwsIfNotFound() {
        when(productRepository.findByBarcodeAndIsActiveTrue("1234567890123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductByBarcode("1234567890123"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    @DisplayName("getProductsNeedingReorder returns products")
    void getProductsNeedingReorder_returnsProducts() {
        when(productRepository.findProductsNeedingReorder()).thenReturn(List.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.getProductsNeedingReorder();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getProductsWithoutInventory returns products")
    void getProductsWithoutInventory_returnsProducts() {
        when(productRepository.findProductsWithoutInventory()).thenReturn(List.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.getProductsWithoutInventory();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("getRecentProducts returns products")
    void getRecentProducts_returnsProducts() {
        when(productRepository.findProductsCreatedInLastDays(30)).thenReturn(List.of(product));
        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        List<ProductResponseDTO> result = productService.getRecentProducts(30);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSku()).isEqualTo("SKU-001");
    }

    @Test
    @DisplayName("updateReorderLevelByCategory updates reorder level")
    void updateReorderLevelByCategory_updatesReorderLevel() {
        when(categoryRepository.existsById(categoryId)).thenReturn(true);
        when(productRepository.updateReorderLevelByCategory(categoryId, 15)).thenReturn(3);

        int updated = productService.updateReorderLevelByCategory(categoryId, 15);

        assertThat(updated).isEqualTo(3);
    }

    @Test
    @DisplayName("updateReorderLevelByCategory throws if category not found")
    void updateReorderLevelByCategory_throwsIfCategoryNotFound() {
        when(categoryRepository.existsById(categoryId)).thenReturn(false);

        assertThatThrownBy(() -> productService.updateReorderLevelByCategory(categoryId, 15))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Category not found");
    }

    @Test
    @DisplayName("isSkuAvailable returns true if SKU not exists")
    void isSkuAvailable_returnsTrue() {
        when(productRepository.existsBySku("SKU-NEW")).thenReturn(false);

        assertThat(productService.isSkuAvailable("SKU-NEW")).isTrue();
    }

    @Test
    @DisplayName("isSkuAvailable returns false if SKU exists")
    void isSkuAvailable_returnsFalse() {
        when(productRepository.existsBySku("SKU-001")).thenReturn(true);

        assertThat(productService.isSkuAvailable("SKU-001")).isFalse();
    }

    @Test
    @DisplayName("isSkuAvailableForUpdate returns true if SKU not exists for other")
    void isSkuAvailableForUpdate_returnsTrue() {
        when(productRepository.existsBySkuAndIdNot("SKU-NEW", productId)).thenReturn(false);

        assertThat(productService.isSkuAvailableForUpdate("SKU-NEW", productId)).isTrue();
    }

    @Test
    @DisplayName("isSkuAvailableForUpdate returns false if SKU exists for other")
    void isSkuAvailableForUpdate_returnsFalse() {
        when(productRepository.existsBySkuAndIdNot("SKU-001", productId)).thenReturn(true);

        assertThat(productService.isSkuAvailableForUpdate("SKU-001", productId)).isFalse();
    }

    @Test
    @DisplayName("getProductCountByCategory returns count")
    void getProductCountByCategory_returnsCount() {
        when(productRepository.countByCategoryId(categoryId)).thenReturn(5L);

        assertThat(productService.getProductCountByCategory(categoryId)).isEqualTo(5L);
    }

    @Test
    @DisplayName("getProductCountBySupplier returns count")
    void getProductCountBySupplier_returnsCount() {
        when(productRepository.countBySupplierId(supplierId)).thenReturn(7L);

        assertThat(productService.getProductCountBySupplier(supplierId)).isEqualTo(7L);
    }
}
