package com.inventory.service;

import com.inventory.dto.ProductCreateDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.dto.ProductUpdateDTO;
import com.inventory.dto.ProductSearchCriteriaDTO;
import com.inventory.exception.EntityNotFoundException;
import com.inventory.exception.BusinessException;
import com.inventory.mapper.ProductMapper;
import com.inventory.model.Product;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.SupplierRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductMapper productMapper;

    @Autowired
    public ProductService(ProductRepository productRepository,
                         CategoryRepository categoryRepository,
                         SupplierRepository supplierRepository,
                         ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.productMapper = productMapper;
    }

    /**
     * Get all active products with pagination
     */
    public Page<ProductResponseDTO> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findByIsActiveTrue(pageable);
        return products.map(productMapper::toResponseDTO);
    }

    /**
     * Get product by ID
     */
    public ProductResponseDTO getProductById(UUID id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
        return productMapper.toResponseDTO(product);
    }

    /**
     * Get product by SKU
     */
    public ProductResponseDTO getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku)
            .orElseThrow(() -> new EntityNotFoundException("Product not found with SKU: " + sku));
        return productMapper.toResponseDTO(product);
    }

    /**
     * Create a new product
     */
    @Transactional
    public ProductResponseDTO createProduct(ProductCreateDTO createDTO) {
        validateProductCreate(createDTO);

        Product product = productMapper.toEntity(createDTO);

        // Set category if provided
        if (createDTO.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(createDTO.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + createDTO.getCategoryId())));
        }

        // Set supplier if provided
        if (createDTO.getSupplierId() != null) {
            product.setSupplier(supplierRepository.findById(createDTO.getSupplierId())
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found with id: " + createDTO.getSupplierId())));
        }

        Product savedProduct = productRepository.save(product);
        return productMapper.toResponseDTO(savedProduct);
    }

    /**
     * Update an existing product
     */
    @Transactional
    public ProductResponseDTO updateProduct(UUID id, ProductUpdateDTO updateDTO) {
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));

        validateProductUpdate(id, updateDTO);

        // Update fields
        productMapper.updateEntity(updateDTO, existingProduct);

        // Update category if provided
        if (updateDTO.getCategoryId() != null) {
            existingProduct.setCategory(categoryRepository.findById(updateDTO.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + updateDTO.getCategoryId())));
        }

        // Update supplier if provided
        if (updateDTO.getSupplierId() != null) {
            existingProduct.setSupplier(supplierRepository.findById(updateDTO.getSupplierId())
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found with id: " + updateDTO.getSupplierId())));
        }

        Product savedProduct = productRepository.save(existingProduct);
        return productMapper.toResponseDTO(savedProduct);
    }

    /**
     * Soft delete a product
     */
    @Transactional
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));

        // Check if product has any inventory before deletion
        if (!product.getInventoryItems().isEmpty()) {
            throw new BusinessException("Cannot delete product with existing inventory. Please remove inventory first.");
        }

        product.setIsActive(false);
        productRepository.save(product);
    }

    /**
     * Search products with various criteria
     */
    public Page<ProductResponseDTO> searchProducts(ProductSearchCriteriaDTO criteria, Pageable pageable) {
        Page<Product> products = productRepository.findProductsWithCriteria(
            criteria.getQuery(),
            criteria.getCategoryId(),
            criteria.getSupplierId(),
            criteria.getMinPrice(),
            criteria.getMaxPrice(),
            pageable
        );
        return products.map(productMapper::toResponseDTO);
    }

    /**
     * Simple text search in product name, SKU, and description
     */
    public Page<ProductResponseDTO> searchProducts(String query, Pageable pageable) {
        Page<Product> products = productRepository.searchProducts(query, pageable);
        return products.map(productMapper::toResponseDTO);
    }

    /**
     * Get products with low stock levels
     */
    public List<ProductResponseDTO> getProductsWithLowStock() {
        List<Product> products = productRepository.findProductsWithLowStock();
        return products.stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get products with low stock levels with pagination
     */
    public Page<ProductResponseDTO> getProductsWithLowStock(Pageable pageable) {
        Page<Product> products = productRepository.findProductsWithLowStock(pageable);
        return products.map(productMapper::toResponseDTO);
    }

    /**
     * Get products by category
     */
    public List<ProductResponseDTO> getProductsByCategory(UUID categoryId) {
        List<Product> products = productRepository.findByCategoryIdAndIsActiveTrue(categoryId);
        return products.stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get products by supplier
     */
    public List<ProductResponseDTO> getProductsBySupplier(UUID supplierId) {
        List<Product> products = productRepository.findBySupplierIdAndIsActiveTrue(supplierId);
        return products.stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get products by price range
     */
    public List<ProductResponseDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<Product> products = productRepository.findByUnitPriceBetweenAndIsActiveTrue(minPrice, maxPrice);
        return products.stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get product by barcode
     */
    public ProductResponseDTO getProductByBarcode(String barcode) {
        Product product = productRepository.findByBarcodeAndIsActiveTrue(barcode)
            .orElseThrow(() -> new EntityNotFoundException("Product not found with barcode: " + barcode));
        return productMapper.toResponseDTO(product);
    }

    /**
     * Get products that need reordering
     */
    public List<ProductResponseDTO> getProductsNeedingReorder() {
        List<Product> products = productRepository.findProductsNeedingReorder();
        return products.stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get products without any inventory
     */
    public List<ProductResponseDTO> getProductsWithoutInventory() {
        List<Product> products = productRepository.findProductsWithoutInventory();
        return products.stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get recently created products
     */
    public List<ProductResponseDTO> getRecentProducts(int days) {
        List<Product> products = productRepository.findProductsCreatedInLastDays(days);
        return products.stream()
            .map(productMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Bulk update reorder levels by category
     */
    @Transactional
    public int updateReorderLevelByCategory(UUID categoryId, Integer reorderLevel) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new EntityNotFoundException("Category not found with id: " + categoryId);
        }
        return productRepository.updateReorderLevelByCategory(categoryId, reorderLevel);
    }

    /**
     * Check if SKU is available for use
     */
    public boolean isSkuAvailable(String sku) {
        return !productRepository.existsBySku(sku);
    }

    /**
     * Check if SKU is available for update (excluding current product)
     */
    public boolean isSkuAvailableForUpdate(String sku, UUID excludeId) {
        return !productRepository.existsBySkuAndIdNot(sku, excludeId);
    }

    /**
     * Get product count by category
     */
    public Long getProductCountByCategory(UUID categoryId) {
        return productRepository.countByCategoryId(categoryId);
    }

    /**
     * Get product count by supplier
     */
    public Long getProductCountBySupplier(UUID supplierId) {
        return productRepository.countBySupplierId(supplierId);
    }

    // Private validation methods

    private void validateProductCreate(ProductCreateDTO createDTO) {
        // Validate SKU uniqueness
        if (productRepository.existsBySku(createDTO.getSku())) {
            throw new BusinessException("Product with SKU '" + createDTO.getSku() + "' already exists");
        }

        // Validate pricing
        validatePricing(createDTO.getUnitPrice(), createDTO.getCostPrice());

        // Validate unit of measure
        validateUnitOfMeasure(createDTO.getUnitOfMeasure());

        // Validate reorder quantities
        validateReorderQuantities(createDTO.getReorderLevel(), createDTO.getReorderQuantity());
    }

    private void validateProductUpdate(UUID id, ProductUpdateDTO updateDTO) {
        // Validate SKU uniqueness if SKU is being changed
        if (StringUtils.hasText(updateDTO.getSku()) &&
            !isSkuAvailableForUpdate(updateDTO.getSku(), id)) {
            throw new BusinessException("Product with SKU '" + updateDTO.getSku() + "' already exists");
        }

        // Validate pricing if provided
        if (updateDTO.getUnitPrice() != null && updateDTO.getCostPrice() != null) {
            validatePricing(updateDTO.getUnitPrice(), updateDTO.getCostPrice());
        }

        // Validate unit of measure if provided
        if (StringUtils.hasText(updateDTO.getUnitOfMeasure())) {
            validateUnitOfMeasure(updateDTO.getUnitOfMeasure());
        }

        // Validate reorder quantities if provided
        if (updateDTO.getReorderLevel() != null && updateDTO.getReorderQuantity() != null) {
            validateReorderQuantities(updateDTO.getReorderLevel(), updateDTO.getReorderQuantity());
        }
    }

    private void validatePricing(BigDecimal unitPrice, BigDecimal costPrice) {
        if (unitPrice != null && costPrice != null) {
            if (unitPrice.compareTo(costPrice) < 0) {
                throw new BusinessException("Unit price cannot be less than cost price");
            }
        }
    }

    private void validateUnitOfMeasure(String unitOfMeasure) {
        if (StringUtils.hasText(unitOfMeasure)) {
            List<String> validUnits = List.of(
                "each", "kg", "lb", "g", "oz", "liter", "ml", "gallon",
                "m", "cm", "ft", "in", "box", "pack", "case", "dozen"
            );
            if (!validUnits.contains(unitOfMeasure.toLowerCase())) {
                throw new BusinessException("Invalid unit of measure: " + unitOfMeasure);
            }
        }
    }

    private void validateReorderQuantities(Integer reorderLevel, Integer reorderQuantity) {
        if (reorderLevel != null && reorderLevel < 0) {
            throw new BusinessException("Reorder level cannot be negative");
        }
        if (reorderQuantity != null && reorderQuantity <= 0) {
            throw new BusinessException("Reorder quantity must be positive");
        }
    }
}
