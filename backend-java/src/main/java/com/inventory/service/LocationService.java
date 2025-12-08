package com.inventory.service;

import com.inventory.dto.LocationCreateDTO;
import com.inventory.dto.LocationDTO;
import com.inventory.model.Location;
import com.inventory.repository.LocationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public Page<LocationDTO> getAllLocations(Pageable pageable) {
        return locationRepository.findAll(pageable).map(this::mapToDTO);
    }

    public LocationDTO getLocationById(UUID id) {
        return locationRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }

    @Transactional
    public LocationDTO createLocation(LocationCreateDTO createDTO) {
        if (locationRepository.existsByName(createDTO.getName())) {
            throw new RuntimeException("Location with this name already exists");
        }

        Location location = new Location();
        mapToEntity(location, createDTO);
        return mapToDTO(locationRepository.save(location));
    }

    @Transactional
    public LocationDTO updateLocation(UUID id, LocationCreateDTO updateDTO) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Location not found"));

        mapToEntity(location, updateDTO);
        return mapToDTO(locationRepository.save(location));
    }

    @Transactional
    public void deleteLocation(UUID id) {
        if (!locationRepository.existsById(id)) {
            throw new RuntimeException("Location not found");
        }
        locationRepository.deleteById(id);
    }

    private LocationDTO mapToDTO(Location location) {
        LocationDTO dto = new LocationDTO();
        dto.setId(location.getId());
        dto.setName(location.getName());
        dto.setAddress(location.getAddress());
        dto.setCity(location.getCity());
        dto.setState(location.getState());
        dto.setZipCode(location.getZipCode());
        dto.setType(location.getType());
        dto.setActive(location.isActive());
        return dto;
    }

    private void mapToEntity(Location location, LocationCreateDTO dto) {
        location.setName(dto.getName());
        location.setAddress(dto.getAddress());
        location.setCity(dto.getCity());
        location.setState(dto.getState());
        location.setZipCode(dto.getZipCode());
        location.setType(dto.getType());
        location.setActive(dto.isActive());
    }
}
