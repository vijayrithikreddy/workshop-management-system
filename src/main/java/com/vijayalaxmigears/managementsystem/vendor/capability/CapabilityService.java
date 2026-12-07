package com.vijayalaxmigears.managementsystem.vendor.capability;

import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityRequestDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityUpdateDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.enums.CapabilityStatus;

import java.util.List;

public interface CapabilityService {

    CapabilityResponseDTO createCapability(
            CapabilityRequestDTO requestDTO
    );

    List<CapabilityResponseDTO> getAllCapabilities();

    CapabilityResponseDTO getCapabilityById(Long id);

    CapabilityResponseDTO updateCapability(
            Long id,
            CapabilityUpdateDTO updateDTO
    );

    CapabilityResponseDTO updateCapabilityStatus(
            Long id,
            CapabilityStatus status
    );

    List<CapabilityResponseDTO> searchCapabilities(String query);

    List<CapabilityResponseDTO> getActiveCapabilities();

    List<CapabilityResponseDTO> getCapabilitiesByStatus(
            CapabilityStatus status
    );
}