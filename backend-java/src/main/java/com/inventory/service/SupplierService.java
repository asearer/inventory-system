package com.inventory.service;

import com.inventory.dto.SupplierCreateDTO;
import com.inventory.dto.SupplierDTO;
import com.inventory.model.Supplier;
import com.inventory.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public Page<SupplierDTO> getAllSuppliers(Pageable pageable) {
        return supplierRepository.findAll(pageable).map(this::mapToDTO);
    }

    public SupplierDTO getSupplierById(UUID id) {
        return supplierRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
    }

    @Transactional
    public SupplierDTO createSupplier(SupplierCreateDTO createDTO) {
        if (supplierRepository.existsByName(createDTO.getName())) {
            throw new RuntimeException("Supplier with this name already exists");
        }

        Supplier supplier = new Supplier();
        mapToEntity(supplier, createDTO);
        return mapToDTO(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierDTO updateSupplier(UUID id, SupplierCreateDTO updateDTO) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        mapToEntity(supplier, updateDTO);
        return mapToDTO(supplierRepository.save(supplier));
    }

    @Transactional
    public void deleteSupplier(UUID id) {
        if (!supplierRepository.existsById(id)) {
            throw new RuntimeException("Supplier not found");
        }
        supplierRepository.deleteById(id);
    }

    private SupplierDTO mapToDTO(Supplier supplier) {
        SupplierDTO dto = new SupplierDTO();
        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setContactPerson(supplier.getContactPerson());
        dto.setEmail(supplier.getEmail());
        dto.setPhone(supplier.getPhone());
        dto.setAddress(supplier.getAddress());
        dto.setCity(supplier.getCity());
        dto.setState(supplier.getState());
        dto.setZipCode(supplier.getZipCode());
        dto.setCountry(supplier.getCountry());
        return dto;
    }

    private void mapToEntity(Supplier supplier, SupplierCreateDTO dto) {
        supplier.setName(dto.getName());
        supplier.setContactPerson(dto.getContactPerson());
        supplier.setEmail(dto.getEmail());
        supplier.setPhone(dto.getPhone());
        supplier.setAddress(dto.getAddress());
        supplier.setCity(dto.getCity());
        supplier.setState(dto.getState());
        supplier.setZipCode(dto.getZipCode());
        supplier.setCountry(dto.getCountry());
    }
}
