package com.inventory.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_products_sku", columnList = "sku"),
    @Index(name = "idx_products_name", columnList = "name"),
    @Index(name = "idx_products_category", columnList = "category_id"),
    @Index(name = "idx_products_supplier", columnList = "supplier_id"),
    @Index(name = "idx_products_active", columnList = "is_active")
})
@SQLDelete(sql = "UPDATE products SET is_active = false WHERE id = ?")
@Where(clause = "is_active = true")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product extends BaseEntity {

    @NotBlank(message = "SKU is required")
    @Size(max = 100, message = "SKU must not exceed 100 characters")
    @Column(name = "sku", nullable = false, unique = true, length = 100)
    private String sku;

    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_products_category"))
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", foreignKey = @ForeignKey(name = "fk_products_supplier"))
    private Supplier supplier;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", message = "Unit price must be non-negative")
    @Digits(integer = 8, fraction = 2, message = "Unit price must have maximum 8 integer digits and 2 decimal places")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @NotNull(message = "Cost price is required")
    @DecimalMin(value = "0.00", message = "Cost price must be non-negative")
    @Digits(integer = 8, fraction = 2, message = "Cost price must have maximum 8 integer digits and 2 decimal places")
    @Column(name = "cost_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal costPrice;

    @NotBlank(message = "Unit of measure is required")
    @Size(max = 20, message = "Unit of measure must not exceed 20 characters")
    @Column(name = "unit_of_measure", nullable = false, length = 20)
    private String unitOfMeasure = "each";

    @Min(value = 0, message = "Reorder level must be non-negative")
    @Column(name = "reorder_level", nullable = false)
    private Integer reorderLevel = 10;

    @Min(value = 1, message = "Reorder quantity must be positive")
    @Column(name = "reorder_quantity", nullable = false)
    private Integer reorderQuantity = 50;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Size(max = 100, message = "Barcode must not exceed 100 characters")
    @Column(name = "barcode", length = 100)
    private String barcode;

    @DecimalMin(value = "0.000", message = "Weight must be non-negative")
    @Digits(integer = 5, fraction = 3, message = "Weight must have maximum 5 integer digits and 3 decimal places")
    @Column(name = "weight", precision = 8, scale = 3)
    private BigDecimal weight;

    @Size(max = 50, message = "Dimensions must not exceed 50 characters")
    @Column(name = "dimensions", length = 50)
    private String dimensions;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Inventory> inventoryItems = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StockMovement> stockMovements = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PurchaseOrderItem> purchaseOrderItems = new ArrayList<>();

    // Constructors
    public Product() {
        super();
    }

    public Product(String sku, String name, BigDecimal unitPrice, BigDecimal costPrice) {
        this();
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public List<Inventory> getInventoryItems() {
        return inventoryItems;
    }

    public void setInventoryItems(List<Inventory> inventoryItems) {
        this.inventoryItems = inventoryItems;
    }

    public List<StockMovement> getStockMovements() {
        return stockMovements;
    }

    public void setStockMovements(List<StockMovement> stockMovements) {
        this.stockMovements = stockMovements;
    }

    public List<PurchaseOrderItem> getPurchaseOrderItems() {
        return purchaseOrderItems;
    }

    public void setPurchaseOrderItems(List<PurchaseOrderItem> purchaseOrderItems) {
        this.purchaseOrderItems = purchaseOrderItems;
    }

    // Business methods
    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(this.isActive);
    }

    public BigDecimal getMargin() {
        if (unitPrice == null || costPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.subtract(costPrice);
    }

    public BigDecimal getMarginPercentage() {
        if (costPrice == null || costPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return getMargin().divide(costPrice, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    public void addInventoryItem(Inventory inventory) {
        inventoryItems.add(inventory);
        inventory.setProduct(this);
    }

    public void removeInventoryItem(Inventory inventory) {
        inventoryItems.remove(inventory);
        inventory.setProduct(null);
    }

    public void addStockMovement(StockMovement stockMovement) {
        stockMovements.add(stockMovement);
        stockMovement.setProduct(this);
    }

    public void addPurchaseOrderItem(PurchaseOrderItem item) {
        purchaseOrderItems.add(item);
        item.setProduct(this);
    }

    // Validation methods
    @AssertTrue(message = "Unit price should not be less than cost price")
    public boolean isUnitPriceValid() {
        if (unitPrice == null || costPrice == null) {
            return true; // Let @NotNull handle null validation
        }
        return unitPrice.compareTo(costPrice) >= 0;
    }

    @Override
    public String toString() {
        return String.format("Product{id=%s, sku='%s', name='%s', unitPrice=%s, costPrice=%s, isActive=%s}",
                getId(), sku, name, unitPrice, costPrice, isActive);
    }
}
