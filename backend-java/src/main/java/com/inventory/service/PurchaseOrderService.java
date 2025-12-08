package com.inventory.service;

import com.inventory.dto.PurchaseOrderCreateDTO;
import com.inventory.dto.PurchaseOrderDTO;
import com.inventory.dto.PurchaseOrderItemCreateDTO;
import com.inventory.dto.PurchaseOrderItemDTO;
import com.inventory.model.Location;
import com.inventory.model.Product;
import com.inventory.model.PurchaseOrder;
import com.inventory.model.PurchaseOrderItem;
import com.inventory.model.Supplier;
import com.inventory.repository.LocationRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.PurchaseOrderRepository;
import com.inventory.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository poRepository;
    private final SupplierRepository supplierRepository;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;

    public PurchaseOrderService(PurchaseOrderRepository poRepository,
                              SupplierRepository supplierRepository,
                              LocationRepository locationRepository,
                              ProductRepository productRepository) {
        this.poRepository = poRepository;
        this.supplierRepository = supplierRepository;
        this.locationRepository = locationRepository;
        this.productRepository = productRepository;
    }

    public Page<PurchaseOrderDTO> getAllPurchaseOrders(Pageable pageable) {
        return poRepository.findAll(pageable).map(this::mapToDTO);
    }

    public PurchaseOrderDTO getPurchaseOrderById(UUID id) {
        return poRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Purchase Order not found"));
    }

    @Transactional
    public PurchaseOrderDTO createPurchaseOrder(PurchaseOrderCreateDTO createDTO) {
        PurchaseOrder po = new PurchaseOrder();
        
        // Generate a simple PO Number
        po.setPoNumber("PO-" + System.currentTimeMillis());
        
        Supplier supplier = supplierRepository.findById(createDTO.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        po.setSupplier(supplier);
        
        Location location = locationRepository.findById(createDTO.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));
        po.setLocation(location);
        
        po.setOrderDate(createDTO.getOrderDate());
        po.setExpectedDate(createDTO.getExpectedDate());
        po.setStatus("PENDING");
        po.setNotes(createDTO.getNotes());
        
        double totalAmount = 0;
        List<PurchaseOrderItem> items = new ArrayList<>();
        
        for (PurchaseOrderItemCreateDTO itemDTO : createDTO.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemDTO.getProductId()));
                    
            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setPurchaseOrder(po);
            item.setProduct(product);
            item.setQuantityOrdered(itemDTO.getQuantityOrdered());
            item.setUnitPrice(itemDTO.getUnitPrice());
            item.setTotalPrice(itemDTO.getQuantityOrdered() * itemDTO.getUnitPrice());
            
            items.add(item);
            totalAmount += item.getTotalPrice();
        }
        
        po.setItems(items);
        po.setTotalAmount(totalAmount);
        
        return mapToDTO(poRepository.save(po));
    }
    
    private PurchaseOrderDTO mapToDTO(PurchaseOrder po) {
        PurchaseOrderDTO dto = new PurchaseOrderDTO();
        dto.setId(po.getId());
        dto.setPoNumber(po.getPoNumber());
        dto.setSupplierId(po.getSupplier().getId());
        dto.setSupplierName(po.getSupplier().getName());
        dto.setLocationId(po.getLocation().getId());
        dto.setLocationName(po.getLocation().getName());
        dto.setStatus(po.getStatus());
        dto.setOrderDate(po.getOrderDate());
        dto.setExpectedDate(po.getExpectedDate());
        dto.setReceivedDate(po.getReceivedDate());
        dto.setTotalAmount(po.getTotalAmount());
        dto.setNotes(po.getNotes());
        
        if (po.getItems() != null) {
            dto.setItems(po.getItems().stream().map(this::mapItemToDTO).collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private PurchaseOrderItemDTO mapItemToDTO(PurchaseOrderItem item) {
        PurchaseOrderItemDTO dto = new PurchaseOrderItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setProductSku(item.getProduct().getSku());
        dto.setQuantityOrdered(item.getQuantityOrdered());
        dto.setQuantityReceived(item.getQuantityReceived());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTotalPrice(item.getTotalPrice());
        return dto;
    }
}
