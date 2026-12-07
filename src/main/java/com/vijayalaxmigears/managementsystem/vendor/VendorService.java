package com.vijayalaxmigears.managementsystem.vendor;

import com.vijayalaxmigears.managementsystem.vendor.dto.VendorRequestDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorUpdateDTO;
import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;

import java.util.List;

public interface VendorService {

    // Create vendor
    VendorResponseDTO createVendor(VendorRequestDTO requestDTO);

    // Retrieve all vendors
    List<VendorResponseDTO> getAllVendors();

    // Retrieve vendor by ID
    VendorResponseDTO getVendorById(Long id);

    // Update vendor details
    VendorResponseDTO updateVendor(Long id, VendorUpdateDTO updateDTO);

    // Update vendor status
    VendorResponseDTO updateVendorStatus(Long id, VendorStatus status);

    // Search by shop name or contact number
    List<VendorResponseDTO> searchVendors(String query);

    // Filter by vendor status
    List<VendorResponseDTO> getVendorsByStatus(VendorStatus status);
}