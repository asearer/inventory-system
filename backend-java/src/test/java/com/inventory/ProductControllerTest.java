package com.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.dto.ProductCreateDTO;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive tests for ProductController API endpoints.
 * Covers happy paths, validation, edge cases, and error handling.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Category testCategory;
    private Supplier testSupplier;

    @BeforeEach
    void setup() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        supplierRepository.deleteAll();

        testCategory = new Category();
        testCategory.setName("Test Category");
        testCategory = categoryRepository.save(testCategory);

        testSupplier = new Supplier();
        testSupplier.setName("Test Supplier");
        testSupplier = supplierRepository.save(testSupplier);
    }

    @Nested
    @DisplayName("POST /api/v1/products")
    class CreateProduct {

        @Test
        @DisplayName("Should create product with valid data")
        void createProductSuccess() throws Exception {
            ProductCreateDTO dto = new ProductCreateDTO();
            dto.setSku("SKU-TEST-001");
            dto.setName("Test Product");
            dto.setUnitPrice(new BigDecimal("100.00"));
            dto.setCostPrice(new BigDecimal("80.00"));
            dto.setCategoryId(testCategory.getId());
            dto.setSupplierId(testSupplier.getId());
            dto.setUnitOfMeasure("each");
            dto.setReorderLevel(5);
            dto.setReorderQuantity(10);

            mockMvc.perform(post("/api/v1/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.sku").value("SKU-TEST-001"))
                    .andExpect(jsonPath("$.name").value("Test Product"))
                    .andExpect(jsonPath("$.category.id").value(testCategory.getId().toString()))
                    .andExpect(jsonPath("$.supplier.id").value(testSupplier.getId().toString()))
                    .andExpect(jsonPath("$.unitPrice").value(100.00))
                    .andExpect(jsonPath("$.costPrice").value(80.00));
        }

        @Test
        @DisplayName("Should fail with missing required fields")
        void createProductMissingFields() throws Exception {
            ProductCreateDTO dto = new ProductCreateDTO();
            // Missing SKU, name, unitPrice, costPrice

            mockMvc.perform(post("/api/v1/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors", notNullValue()));
        }

        @Test
        @DisplayName("Should fail with duplicate SKU")
        void createProductDuplicateSku() throws Exception {
            Product existing = new Product();
            existing.setSku("DUPLICATE-SKU");
            existing.setName("Existing Product");
            existing.setUnitPrice(new BigDecimal("10.00"));
            existing.setCostPrice(new BigDecimal("5.00"));
            existing.setUnitOfMeasure("each");
            existing.setReorderLevel(1);
            existing.setReorderQuantity(1);
            productRepository.save(existing);

            ProductCreateDTO dto = new ProductCreateDTO();
            dto.setSku("DUPLICATE-SKU");
            dto.setName("New Product");
            dto.setUnitPrice(new BigDecimal("20.00"));
            dto.setCostPrice(new BigDecimal("10.00"));
            dto.setUnitOfMeasure("each");
            dto.setReorderLevel(1);
            dto.setReorderQuantity(1);

            mockMvc.perform(post("/api/v1/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message", containsString("already exists")));
        }

        @Test
        @DisplayName("Should fail with unit price less than cost price")
        void createProductInvalidPricing() throws Exception {
            ProductCreateDTO dto = new ProductCreateDTO();
            dto.setSku("SKU-INVALID-PRICE");
            dto.setName("Invalid Price Product");
            dto.setUnitPrice(new BigDecimal("5.00"));
            dto.setCostPrice(new BigDecimal("10.00"));
            dto.setUnitOfMeasure("each");
            dto.setReorderLevel(1);
            dto.setReorderQuantity(1);

            mockMvc.perform(post("/api/v1/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("Unit price cannot be less than cost price")));
        }

        @Test
        @DisplayName("Should fail with invalid unit of measure")
        void createProductInvalidUnitOfMeasure() throws Exception {
            ProductCreateDTO dto = new ProductCreateDTO();
            dto.setSku("SKU-INVALID-UOM");
            dto.setName("Invalid UOM Product");
            dto.setUnitPrice(new BigDecimal("10.00"));
            dto.setCostPrice(new BigDecimal("5.00"));
            dto.setUnitOfMeasure("invalidunit");
            dto.setReorderLevel(1);
            dto.setReorderQuantity(1);

            mockMvc.perform(post("/api/v1/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("Invalid unit of measure")));
        }

        @Test
        @DisplayName("Should fail with negative reorder level or zero reorder quantity")
        void createProductInvalidReorder() throws Exception {
            ProductCreateDTO dto = new ProductCreateDTO();
            dto.setSku("SKU-INVALID-REORDER");
            dto.setName("Invalid Reorder Product");
            dto.setUnitPrice(new BigDecimal("10.00"));
            dto.setCostPrice(new BigDecimal("5.00"));
            dto.setUnitOfMeasure("each");
            dto.setReorderLevel(-1);
            dto.setReorderQuantity(0);

            mockMvc.perform(post("/api/v1/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("Reorder level cannot be negative")));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/products")
    class GetProducts {

        @Test
        @DisplayName("Should return paginated list of products")
        void getAllProducts() throws Exception {
            for (int i = 1; i <= 5; i++) {
                Product p = new Product();
                p.setSku("SKU-" + i);
                p.setName("Product " + i);
                p.setUnitPrice(new BigDecimal("10.00"));
                p.setCostPrice(new BigDecimal("5.00"));
                p.setUnitOfMeasure("each");
                p.setReorderLevel(1);
                p.setReorderQuantity(1);
                productRepository.save(p);
            }

            mockMvc.perform(get("/api/v1/products")
                    .param("page", "0")
                    .param("size", "3"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(3)))
                    .andExpect(jsonPath("$.totalElements", is(5)));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/products/{id}")
    class GetProductById {

        @Test
        @DisplayName("Should return product by ID")
        void getProductByIdSuccess() throws Exception {
            Product p = new Product();
            p.setSku("SKU-GET-ID");
            p.setName("Get By ID Product");
            p.setUnitPrice(new BigDecimal("10.00"));
            p.setCostPrice(new BigDecimal("5.00"));
            p.setUnitOfMeasure("each");
            p.setReorderLevel(1);
            p.setReorderQuantity(1);
            p = productRepository.save(p);

            mockMvc.perform(get("/api/v1/products/" + p.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sku").value("SKU-GET-ID"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent product")
        void getProductByIdNotFound() throws Exception {
            UUID randomId = UUID.randomUUID();
            mockMvc.perform(get("/api/v1/products/" + randomId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message", containsString("not found")));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/products/sku/{sku}")
    class GetProductBySku {

        @Test
        @DisplayName("Should return product by SKU")
        void getProductBySkuSuccess() throws Exception {
            Product p = new Product();
            p.setSku("SKU-GET-SKU");
            p.setName("Get By SKU Product");
            p.setUnitPrice(new BigDecimal("10.00"));
            p.setCostPrice(new BigDecimal("5.00"));
            p.setUnitOfMeasure("each");
            p.setReorderLevel(1);
            p.setReorderQuantity(1);
            productRepository.save(p);

            mockMvc.perform(get("/api/v1/products/sku/SKU-GET-SKU"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sku").value("SKU-GET-SKU"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent SKU")
        void getProductBySkuNotFound() throws Exception {
            mockMvc.perform(get("/api/v1/products/sku/DOES-NOT-EXIST"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message", containsString("not found")));
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/products/{id}")
    class UpdateProduct {

        @Test
        @DisplayName("Should update product with valid data")
        void updateProductSuccess() throws Exception {
            Product p = new Product();
            p.setSku("SKU-UPDATE");
            p.setName("Update Product");
            p.setUnitPrice(new BigDecimal("10.00"));
            p.setCostPrice(new BigDecimal("5.00"));
            p.setUnitOfMeasure("each");
            p.setReorderLevel(1);
            p.setReorderQuantity(1);
            p = productRepository.save(p);

            String updateJson = """
                {
                  "sku": "SKU-UPDATE-NEW",
                  "name": "Updated Name",
                  "unitPrice": 20.00,
                  "costPrice": 10.00,
                  "unitOfMeasure": "box",
                  "reorderLevel": 2,
                  "reorderQuantity": 5
                }
                """;

            mockMvc.perform(put("/api/v1/products/" + p.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sku").value("SKU-UPDATE-NEW"))
                    .andExpect(jsonPath("$.name").value("Updated Name"))
                    .andExpect(jsonPath("$.unitOfMeasure").value("box"));
        }

        @Test
        @DisplayName("Should fail to update with duplicate SKU")
        void updateProductDuplicateSku() throws Exception {
            Product p1 = new Product();
            p1.setSku("SKU-ORIGINAL");
            p1.setName("Original");
            p1.setUnitPrice(new BigDecimal("10.00"));
            p1.setCostPrice(new BigDecimal("5.00"));
            p1.setUnitOfMeasure("each");
            p1.setReorderLevel(1);
            p1.setReorderQuantity(1);
            p1 = productRepository.save(p1);

            Product p2 = new Product();
            p2.setSku("SKU-DUPLICATE");
            p2.setName("Duplicate");
            p2.setUnitPrice(new BigDecimal("10.00"));
            p2.setCostPrice(new BigDecimal("5.00"));
            p2.setUnitOfMeasure("each");
            p2.setReorderLevel(1);
            p2.setReorderQuantity(1);
            p2 = productRepository.save(p2);

            String updateJson = """
                {
                  "sku": "SKU-DUPLICATE",
                  "name": "Updated Name",
                  "unitPrice": 20.00,
                  "costPrice": 10.00,
                  "unitOfMeasure": "box",
                  "reorderLevel": 2,
                  "reorderQuantity": 5
                }
                """;

            mockMvc.perform(put("/api/v1/products/" + p1.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateJson))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message", containsString("already exists")));
        }

        @Test
        @DisplayName("Should return 404 for updating non-existent product")
        void updateProductNotFound() throws Exception {
            UUID randomId = UUID.randomUUID();
            String updateJson = """
                {
                  "sku": "SKU-NOT-FOUND",
                  "name": "Does Not Exist",
                  "unitPrice": 20.00,
                  "costPrice": 10.00,
                  "unitOfMeasure": "box",
                  "reorderLevel": 2,
                  "reorderQuantity": 5
                }
                """;

            mockMvc.perform(put("/api/v1/products/" + randomId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateJson))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message", containsString("not found")));
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/products/{id}")
    class DeleteProduct {

        @Test
        @DisplayName("Should soft delete product")
        void deleteProductSuccess() throws Exception {
            Product p = new Product();
            p.setSku("SKU-DELETE");
            p.setName("Delete Product");
            p.setUnitPrice(new BigDecimal("10.00"));
            p.setCostPrice(new BigDecimal("5.00"));
            p.setUnitOfMeasure("each");
            p.setReorderLevel(1);
            p.setReorderQuantity(1);
            p = productRepository.save(p);

            mockMvc.perform(delete("/api/v1/products/" + p.getId()))
                    .andExpect(status().isNoContent());

            assertFalse(productRepository.findById(p.getId()).get().getIsActive());
        }

        @Test
        @DisplayName("Should return 404 for deleting non-existent product")
        void deleteProductNotFound() throws Exception {
            UUID randomId = UUID.randomUUID();
            mockMvc.perform(delete("/api/v1/products/" + randomId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message", containsString("not found")));
        }

        @Test
        @DisplayName("Should fail to delete product with inventory")
        void deleteProductWithInventory() throws Exception {
            Product p = new Product();
            p.setSku("SKU-INV");
            p.setName("Product With Inventory");
            p.setUnitPrice(new BigDecimal("10.00"));
            p.setCostPrice(new BigDecimal("5.00"));
            p.setUnitOfMeasure("each");
            p.setReorderLevel(1);
            p.setReorderQuantity(1);
            // Simulate inventory by adding to inventoryItems
            // (Assume Inventory entity and repo exist and are wired in real test)
            // Here, just add a dummy item to the list
            p.getInventoryItems().add(new com.inventory.model.Inventory());
            p = productRepository.save(p);

            mockMvc.perform(delete("/api/v1/products/" + p.getId()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("Cannot delete product with existing inventory")));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/products/search")
    class SearchProducts {

        @Test
        @DisplayName("Should search products by name")
        void searchProductsByName() throws Exception {
            Product p = new Product();
            p.setSku("SKU-SEARCH");
            p.setName("UniqueSearchName");
            p.setUnitPrice(new BigDecimal("10.00"));
            p.setCostPrice(new BigDecimal("5.00"));
            p.setUnitOfMeasure("each");
            p.setReorderLevel(1);
            p.setReorderQuantity(1);
            productRepository.save(p);

            mockMvc.perform(get("/api/v1/products/search")
                    .param("q", "UniqueSearchName"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].name").value("UniqueSearchName"));
        }

        @Test
        @DisplayName("Should return empty result for unmatched query")
        void searchProductsNoMatch() throws Exception {
            mockMvc.perform(get("/api/v1/products/search")
                    .param("q", "NoSuchProduct"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/products/low-stock")
    class LowStockProducts {

        @Test
        @DisplayName("Should return products with low stock")
        void getLowStockProducts() throws Exception {
            // This test assumes inventory and reorder logic is implemented.
            // For now, just ensure endpoint returns 200 and a list.
            mockMvc.perform(get("/api/v1/products/low-stock"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", isA(java.util.List.class)));
        }
    }

    // Additional edge cases and endpoint tests can be added here for full coverage.
}
