package com.vijayalaxmigears.managementsystem.vendor.exception;

public class VendorNotFoundException extends RuntimeException {

    public VendorNotFoundException(Long id) {
        super("Vendor not found with ID: " + id);
    }
}