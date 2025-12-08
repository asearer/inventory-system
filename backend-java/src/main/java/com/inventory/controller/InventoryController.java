package com.inventory.controller;

import com.inventory.dto.InventoryDTO;
import com.inventory.dto.StockAdjustmentDTO;
import com.inventory.dto.StockTransferDTO;
import com.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Inventory", description = "Inventory management")
@SecurityRequirement(name = "Bearer Authentication")
@CrossOrigin(origins = "*", maxAge = 3600)
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    @Operation(summary = "Get all inventory")
    public ResponseEntity<Page<InventoryDTO>> getAllInventory(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(inventoryService.getAllInventory(pageable));
    }
    
    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock inventory")
    public ResponseEntity<Page<InventoryDTO>> getLowStockInventory(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(inventoryService.getLowStockInventory(pageable));
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Adjust stock")
    public ResponseEntity<InventoryDTO> adjustStock(@Valid @RequestBody StockAdjustmentDTO adjustmentDTO) {
        return ResponseEntity.ok(inventoryService.adjustStock(adjustmentDTO));
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Transfer stock")
    public ResponseEntity<Void> transferStock(@Valid @RequestBody StockTransferDTO transferDTO) {
        inventoryService.transferStock(transferDTO);
        return ResponseEntity.ok().build();
    }
}
