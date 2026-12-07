package com.vijayalaxmigears.managementsystem.vendor.capability.exception;

public class CapabilityNotFoundException extends RuntimeException {

    public CapabilityNotFoundException(Long id) {
        super("Capability not found with ID: " + id);
    }
}