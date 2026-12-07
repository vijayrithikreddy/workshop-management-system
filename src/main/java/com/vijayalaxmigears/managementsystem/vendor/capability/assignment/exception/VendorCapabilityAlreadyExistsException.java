package com.vijayalaxmigears.managementsystem.vendor.capability.assignment.exception;

public class VendorCapabilityAlreadyExistsException extends RuntimeException {

    public VendorCapabilityAlreadyExistsException(
            Long vendorId,
            Long capabilityId) {

        super(
            "Capability " + capabilityId +
            " is already assigned to vendor " + vendorId
        );
    }
}