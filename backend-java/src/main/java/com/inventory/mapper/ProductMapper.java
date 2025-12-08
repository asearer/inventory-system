package com.inventory.mapper;

import com.inventory.dto.ProductCreateDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.dto.ProductUpdateDTO;
import com.inventory.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponseDTO toResponseDTO(Product product) {
        if (product == null) return null;

        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setSku(product.getSku());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getUnitPrice());
        dto.setReorderLevel(product.getReorderLevel());
        dto.setActive(product.isActive());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }

        if (product.getSupplier() != null) {
            dto.setSupplierId(product.getSupplier().getId());
            dto.setSupplierName(product.getSupplier().getName());
        }
        
        // Calculate Quantity from Inventory items
        int quantity = product.getInventoryItems().stream()
                .mapToInt(i -> i.getQuantityOnHand())
                .sum();
        dto.setQuantity(quantity);

        return dto;
    }

    public Product toEntity(ProductCreateDTO dto) {
        if (dto == null) return null;

        Product product = new Product();
        product.setSku(dto.getSku());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setUnitPrice(dto.getUnitPrice());
        product.setCostPrice(dto.getCostPrice());
        product.setUnitOfMeasure(dto.getUnitOfMeasure());
        product.setReorderLevel(dto.getReorderLevel());
        product.setReorderQuantity(dto.getReorderQuantity());
        product.setIsActive(true);

        return product;
    }

    public void updateEntity(ProductUpdateDTO dto, Product product) {
        if (dto == null || product == null) return;

        if (dto.getName() != null) product.setName(dto.getName());
        if (dto.getDescription() != null) product.setDescription(dto.getDescription());
        if (dto.getUnitPrice() != null) product.setUnitPrice(dto.getUnitPrice());
        if (dto.getCostPrice() != null) product.setCostPrice(dto.getCostPrice());
        if (dto.getUnitOfMeasure() != null) product.setUnitOfMeasure(dto.getUnitOfMeasure());
        if (dto.getReorderLevel() != null) product.setReorderLevel(dto.getReorderLevel());
        if (dto.getReorderQuantity() != null) product.setReorderQuantity(dto.getReorderQuantity());
    }
}
