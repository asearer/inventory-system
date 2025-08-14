package com.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Data Transfer Object for creating a new product")
public class ProductCreateDTO {

    @NotBlank(message = "SKU is required")
    @Size(max = 100, message = "SKU must not exceed 100 characters")
    @Schema(description = "Product SKU (Stock Keeping Unit)", example = "LAPTOP-001", required = true)
    private String sku;

    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    @Schema(description = "Product name", example = "Business Laptop", required = true)
    private String name;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    @Schema(description = "Product description", example = "High-performance business laptop with 16GB RAM")
    private String description;

    @Schema(description = "Category ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID categoryId;

    @Schema(description = "Supplier ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID supplierId;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", message = "Unit price must be non-negative")
    @Digits(integer = 8, fraction = 2, message = "Unit price must have maximum 8 integer digits and 2 decimal places")
    @Schema(description = "Unit price", example = "999.99", required = true)
    private BigDecimal unitPrice;

    @NotNull(message = "Cost price is required")
    @DecimalMin(value = "0.00", message = "Cost price must be non-negative")
    @Digits(integer = 8, fraction = 2, message = "Cost price must have maximum 8 integer digits and 2 decimal places")
    @Schema(description = "Cost price", example = "750.00", required = true)
    private BigDecimal costPrice;

    @NotBlank(message = "Unit of measure is required")
    @Size(max = 20, message = "Unit of measure must not exceed 20 characters")
    @Pattern(regexp = "^(each|kg|lb|g|oz|liter|ml|gallon|m|cm|ft|in|box|pack|case|dozen)$",
             message = "Invalid unit of measure")
    @Schema(description = "Unit of measure", example = "each", required = true,
            allowableValues = {"each", "kg", "lb", "g", "oz", "liter", "ml", "gallon", "m", "cm", "ft", "in", "box", "pack", "case", "dozen"})
    private String unitOfMeasure = "each";

    @Min(value = 0, message = "Reorder level must be non-negative")
    @Schema(description = "Reorder level (minimum stock level before reordering)", example = "10")
    private Integer reorderLevel = 10;

    @Min(value = 1, message = "Reorder quantity must be positive")
    @Schema(description = "Reorder quantity (quantity to order when stock is low)", example = "50")
    private Integer reorderQuantity = 50;

    @Size(max = 100, message = "Barcode must not exceed 100 characters")
    @Schema(description = "Product barcode", example = "1234567890123")
    private String barcode;

    @DecimalMin(value = "0.000", message = "Weight must be non-negative")
    @Digits(integer = 5, fraction = 3, message = "Weight must have maximum 5 integer digits and 3 decimal places")
    @Schema(description = "Product weight in kg", example = "2.500")
    private BigDecimal weight;

    @Size(max = 50, message = "Dimensions must not exceed 50 characters")
    @Schema(description = "Product dimensions (LxWxH)", example = "35x25x2.5cm")
    private String dimensions;

    // Default constructor
    public ProductCreateDTO() {
    }

    // Constructor with required fields
    public ProductCreateDTO(String sku, String name, BigDecimal unitPrice, BigDecimal costPrice) {
        this.sku = sku;
        this.name = name;
        this.unitPrice = unitPrice;
        this.costPrice = costPrice;
    }

    // Getters and Setters
    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(UUID supplierId) {
        this.supplierId = supplierId;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public Integer getReorderQuantity() {
        return reorderQuantity;
    }

    public void setReorderQuantity(Integer reorderQuantity) {
        this.reorderQuantity = reorderQuantity;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    // Business validation method
    @AssertTrue(message = "Unit price should not be less than cost price")
    public boolean isUnitPriceValid() {
        if (unitPrice == null || costPrice == null) {
            return true; // Let @NotNull handle null validation
        }
        return unitPrice.compareTo(costPrice) >= 0;
    }

    @Override
    public String toString() {
        return String.format("ProductCreateDTO{sku='%s', name='%s', unitPrice=%s, costPrice=%s, unitOfMeasure='%s'}",
                sku, name, unitPrice, costPrice, unitOfMeasure);
    }
}
