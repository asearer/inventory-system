package com.inventory.repository;

import com.inventory.model.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {
    
    Optional<Inventory> findByProductIdAndLocationId(UUID productId, UUID locationId);
    
    // Find inventory where quantity on hand is less than or equal to reorder level
    // Note: Reorder level is on the Product entity
    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand <= i.product.reorderLevel")
    Page<Inventory> findLowStockInventory(Pageable pageable);
}
