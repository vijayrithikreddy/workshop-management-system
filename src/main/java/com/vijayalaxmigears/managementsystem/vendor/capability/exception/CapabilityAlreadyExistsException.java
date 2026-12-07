package com.vijayalaxmigears.managementsystem.vendor.capability.exception;

public class CapabilityAlreadyExistsException extends RuntimeException {

    public CapabilityAlreadyExistsException(String capabilityName) {
        super("Capability already exists with name: " + capabilityName);
    }
}