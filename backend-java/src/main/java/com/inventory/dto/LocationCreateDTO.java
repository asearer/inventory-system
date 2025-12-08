package com.inventory.dto;

import jakarta.validation.constraints.NotBlank;

public class LocationCreateDTO {
    @NotBlank
    private String name;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String type;
    private boolean isActive = true;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
