package com.vijayalaxmigears.managementsystem.vendor.capability.assignment;

import com.vijayalaxmigears.managementsystem.vendor.capability.assignment.dto.VendorCapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorResponseDTO;

import java.util.List;

public interface VendorCapabilityService {

    VendorCapabilityResponseDTO assignCapability(
            Long vendorId,
            Long capabilityId
    );

    void removeCapability(
            Long vendorId,
            Long capabilityId
    );

    List<CapabilityResponseDTO> getVendorCapabilities(Long vendorId);

    List<VendorResponseDTO> getVendorsByCapability(Long capabilityId);

    List<VendorCapabilityResponseDTO> getVendorAssignments(Long vendorId);

    boolean hasCapability(Long vendorId, Long capabilityId);
}