package com.inventory.service;

import com.inventory.dto.InventoryDTO;
import com.inventory.dto.StockAdjustmentDTO;
import com.inventory.dto.StockTransferDTO;
import com.inventory.model.Inventory;
import com.inventory.model.Location;
import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.LocationRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockMovementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final LocationRepository locationRepository;
    private final StockMovementRepository stockMovementRepository;

    public InventoryService(InventoryRepository inventoryRepository,
                            ProductRepository productRepository,
                            LocationRepository locationRepository,
                            StockMovementRepository stockMovementRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.locationRepository = locationRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    public Page<InventoryDTO> getAllInventory(Pageable pageable) {
        return inventoryRepository.findAll(pageable).map(this::mapToDTO);
    }
    
    public Page<InventoryDTO> getLowStockInventory(Pageable pageable) {
        return inventoryRepository.findLowStockInventory(pageable).map(this::mapToDTO);
    }

    @Transactional
    public InventoryDTO adjustStock(StockAdjustmentDTO adjustmentDTO) {
        Product product = productRepository.findById(adjustmentDTO.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Location location = locationRepository.findById(adjustmentDTO.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        Inventory inventory = inventoryRepository.findByProductIdAndLocationId(product.getId(), location.getId())
                .orElseGet(() -> {
                    Inventory newInv = new Inventory();
                    newInv.setProduct(product);
                    newInv.setLocation(location);
                    return newInv;
                });

        int newQuantity = inventory.getQuantityOnHand() + adjustmentDTO.getQuantity();
        if (newQuantity < 0) {
            throw new RuntimeException("Insufficient stock for adjustment");
        }

        inventory.setQuantityOnHand(newQuantity);
        inventory.setQuantityAvailable(newQuantity - inventory.getQuantityReserved());
        
        Inventory savedInventory = inventoryRepository.save(inventory);

        // Record movement
        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setLocation(location);
        movement.setQuantity(adjustmentDTO.getQuantity());
        movement.setMovementType(adjustmentDTO.getMovementType());
        movement.setReferenceNumber(adjustmentDTO.getReferenceNumber());
        movement.setNotes(adjustmentDTO.getNotes());
        stockMovementRepository.save(movement);

        return mapToDTO(savedInventory);
    }

    @Transactional
    public void transferStock(StockTransferDTO transferDTO) {
        // Debit from source
        StockAdjustmentDTO debit = new StockAdjustmentDTO();
        debit.setProductId(transferDTO.getProductId());
        debit.setLocationId(transferDTO.getFromLocationId());
        debit.setQuantity(-transferDTO.getQuantity());
        debit.setMovementType("TRANSFER_OUT");
        debit.setReferenceNumber(transferDTO.getReferenceNumber());
        debit.setNotes("Transfer to " + transferDTO.getToLocationId());
        adjustStock(debit);

        // Credit to destination
        StockAdjustmentDTO credit = new StockAdjustmentDTO();
        credit.setProductId(transferDTO.getProductId());
        credit.setLocationId(transferDTO.getToLocationId());
        credit.setQuantity(transferDTO.getQuantity());
        credit.setMovementType("TRANSFER_IN");
        credit.setReferenceNumber(transferDTO.getReferenceNumber());
        credit.setNotes("Transfer from " + transferDTO.getFromLocationId());
        adjustStock(credit);
    }

    private InventoryDTO mapToDTO(Inventory inventory) {
        InventoryDTO dto = new InventoryDTO();
        dto.setId(inventory.getId());
        dto.setProductId(inventory.getProduct().getId());
        dto.setProductName(inventory.getProduct().getName());
        dto.setProductSku(inventory.getProduct().getSku());
        dto.setLocationId(inventory.getLocation().getId());
        dto.setLocationName(inventory.getLocation().getName());
        dto.setQuantityOnHand(inventory.getQuantityOnHand());
        dto.setQuantityReserved(inventory.getQuantityReserved());
        dto.setQuantityAvailable(inventory.getQuantityAvailable());
        dto.setLastCountedAt(inventory.getLastCountedAt());
        return dto;
    }
}
