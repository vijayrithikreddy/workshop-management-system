package com.vijayalaxmigears.managementsystem.vendor.capability.assignment.exception;

public class VendorCapabilityNotFoundException extends RuntimeException {

    public VendorCapabilityNotFoundException(
            Long vendorId,
            Long capabilityId) {

        super(
            "Capability assignment not found for vendor " +
            vendorId + " and capability " + capabilityId
        );
    }
}