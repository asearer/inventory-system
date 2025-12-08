package com.inventory.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class StockAdjustmentDTO {
    @NotNull
    private UUID productId;
    @NotNull
    private UUID locationId;
    @NotNull
    private Integer quantity; // Negative for reduction
    @NotNull
    private String movementType; // ADJUSTMENT
    private String referenceNumber;
    private String notes;

    // Getters/Setters
    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getMovementType() { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
