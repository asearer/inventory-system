package com.inventory.controller;

import com.inventory.dto.ProductCreateDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.dto.ProductUpdateDTO;
import com.inventory.dto.ProductSearchCriteriaDTO;
import com.inventory.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Product management operations")
@SecurityRequirement(name = "Bearer Authentication")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieve a paginated list of all active products")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved products",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<Page<ProductResponseDTO>> getAllProducts(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ProductResponseDTO> products = productService.getAllProducts(pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieve a specific product by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product found",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ProductResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<ProductResponseDTO> getProductById(
            @Parameter(description = "Product ID", required = true)
            @PathVariable UUID id) {
        ProductResponseDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU", description = "Retrieve a specific product by its SKU")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<ProductResponseDTO> getProductBySku(
            @Parameter(description = "Product SKU", required = true)
            @PathVariable @NotBlank String sku) {
        ProductResponseDTO product = productService.getProductBySku(sku);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/barcode/{barcode}")
    @Operation(summary = "Get product by barcode", description = "Retrieve a specific product by its barcode")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<ProductResponseDTO> getProductByBarcode(
            @Parameter(description = "Product barcode", required = true)
            @PathVariable @NotBlank String barcode) {
        ProductResponseDTO product = productService.getProductByBarcode(barcode);
        return ResponseEntity.ok(product);
    }

    @PostMapping
    @Operation(summary = "Create new product", description = "Create a new product in the inventory")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Product created successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ProductResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Product with SKU already exists"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Parameter(description = "Product data", required = true)
            @Valid @RequestBody ProductCreateDTO createDTO) {
        ProductResponseDTO createdProduct = productService.createProduct(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Update an existing product")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product updated successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "SKU conflict"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @Parameter(description = "Product ID", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated product data", required = true)
            @Valid @RequestBody ProductUpdateDTO updateDTO) {
        ProductResponseDTO updatedProduct = productService.updateProduct(id, updateDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Soft delete a product (mark as inactive)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "400", description = "Cannot delete product with existing inventory"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product ID", required = true)
            @PathVariable UUID id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search products", description = "Search products by various criteria")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid search parameters"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<Page<ProductResponseDTO>> searchProducts(
            @Parameter(description = "Search query (searches in name, SKU, description)")
            @RequestParam(required = false) String q,
            @Parameter(description = "Category ID filter")
            @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Supplier ID filter")
            @RequestParam(required = false) UUID supplierId,
            @Parameter(description = "Minimum price filter")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price filter")
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 20) Pageable pageable) {

        ProductSearchCriteriaDTO criteria = ProductSearchCriteriaDTO.builder()
                .query(q)
                .categoryId(categoryId)
                .supplierId(supplierId)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .build();

        Page<ProductResponseDTO> products = productService.searchProducts(criteria, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products", description = "Get products that are below their reorder level")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Low stock products retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<Page<ProductResponseDTO>> getLowStockProducts(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ProductResponseDTO> products = productService.getProductsWithLowStock(pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category", description = "Retrieve all products in a specific category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(
            @Parameter(description = "Category ID", required = true)
            @PathVariable UUID categoryId) {
        List<ProductResponseDTO> products = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/supplier/{supplierId}")
    @Operation(summary = "Get products by supplier", description = "Retrieve all products from a specific supplier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<List<ProductResponseDTO>> getProductsBySupplier(
            @Parameter(description = "Supplier ID", required = true)
            @PathVariable UUID supplierId) {
        List<ProductResponseDTO> products = productService.getProductsBySupplier(supplierId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/price-range")
    @Operation(summary = "Get products by price range", description = "Retrieve products within a specific price range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid price range"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByPriceRange(
            @Parameter(description = "Minimum price", required = true)
            @RequestParam @Min(0) BigDecimal minPrice,
            @Parameter(description = "Maximum price", required = true)
            @RequestParam @Min(0) BigDecimal maxPrice) {
        List<ProductResponseDTO> products = productService.getProductsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/reorder-needed")
    @Operation(summary = "Get products needing reorder", description = "Get products that need to be reordered")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<List<ProductResponseDTO>> getProductsNeedingReorder() {
        List<ProductResponseDTO> products = productService.getProductsNeedingReorder();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/without-inventory")
    @Operation(summary = "Get products without inventory", description = "Get products that have no inventory items")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<List<ProductResponseDTO>> getProductsWithoutInventory() {
        List<ProductResponseDTO> products = productService.getProductsWithoutInventory();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent products", description = "Get products created in the last N days")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid days parameter"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<List<ProductResponseDTO>> getRecentProducts(
            @Parameter(description = "Number of days", required = false)
            @RequestParam(defaultValue = "30") @Min(1) int days) {
        List<ProductResponseDTO> products = productService.getRecentProducts(days);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/category/{categoryId}/reorder-level")
    @Operation(summary = "Update reorder level by category", description = "Bulk update reorder levels for all products in a category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reorder levels updated successfully"),
        @ApiResponse(responseCode = "404", description = "Category not found"),
        @ApiResponse(responseCode = "400", description = "Invalid reorder level"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<String> updateReorderLevelByCategory(
            @Parameter(description = "Category ID", required = true)
            @PathVariable UUID categoryId,
            @Parameter(description = "New reorder level", required = true)
            @RequestParam @Min(0) Integer reorderLevel) {
        int updatedCount = productService.updateReorderLevelByCategory(categoryId, reorderLevel);
        return ResponseEntity.ok(String.format("Updated reorder level for %d products", updatedCount));
    }

    @GetMapping("/sku-available")
    @Operation(summary = "Check SKU availability", description = "Check if a SKU is available for use")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "SKU availability checked"),
        @ApiResponse(responseCode = "400", description = "Invalid SKU"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public ResponseEntity<Boolean> checkSkuAvailability(
            @Parameter(description = "SKU to check", required = true)
            @RequestParam @NotBlank String sku,
            @Parameter(description = "Product ID to exclude (for updates)")
            @RequestParam(required = false) UUID excludeId) {
        boolean available = excludeId != null ?
                productService.isSkuAvailableForUpdate(sku, excludeId) :
                productService.isSkuAvailable(sku);
        return ResponseEntity.ok(available);
    }

    @GetMapping("/count/category/{categoryId}")
    @Operation(summary = "Get product count by category", description = "Get the number of products in a specific category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product count retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<Long> getProductCountByCategory(
            @Parameter(description = "Category ID", required = true)
            @PathVariable UUID categoryId) {
        Long count = productService.getProductCountByCategory(categoryId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/supplier/{supplierId}")
    @Operation(summary = "Get product count by supplier", description = "Get the number of products from a specific supplier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product count retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER', 'READONLY')")
    public ResponseEntity<Long> getProductCountBySupplier(
            @Parameter(description = "Supplier ID", required = true)
            @PathVariable UUID supplierId) {
        Long count = productService.getProductCountBySupplier(supplierId);
        return ResponseEntity.ok(count);
    }
}
