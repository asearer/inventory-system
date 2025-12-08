package com.inventory.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PurchaseOrderCreateDTO {
    @NotNull
    private UUID supplierId;
    @NotNull
    private UUID locationId;
    @NotNull
    private LocalDateTime orderDate;
    private LocalDateTime expectedDate;
    private String notes;
    @NotNull
    private List<PurchaseOrderItemCreateDTO> items;

    // Getters and Setters
    public UUID getSupplierId() { return supplierId; }
    public void setSupplierId(UUID supplierId) { this.supplierId = supplierId; }
    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public LocalDateTime getExpectedDate() { return expectedDate; }
    public void setExpectedDate(LocalDateTime expectedDate) { this.expectedDate = expectedDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<PurchaseOrderItemCreateDTO> getItems() { return items; }
    public void setItems(List<PurchaseOrderItemCreateDTO> items) { this.items = items; }
}
