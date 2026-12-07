package com.vijayalaxmigears.managementsystem.vendor.capability.assignment;

import com.vijayalaxmigears.managementsystem.vendor.Vendor;
import com.vijayalaxmigears.managementsystem.vendor.VendorRepository;
import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;

import com.vijayalaxmigears.managementsystem.vendor.capability.Capability;
import com.vijayalaxmigears.managementsystem.vendor.capability.CapabilityRepository;
import com.vijayalaxmigears.managementsystem.vendor.capability.enums.CapabilityStatus;

import com.vijayalaxmigears.managementsystem.vendor.capability.assignment.dto.VendorCapabilityResponseDTO;

import com.vijayalaxmigears.managementsystem.vendor.capability.assignment.exception.VendorCapabilityAlreadyExistsException;
import com.vijayalaxmigears.managementsystem.vendor.capability.assignment.exception.VendorCapabilityNotFoundException;

import com.vijayalaxmigears.managementsystem.vendor.capability.exception.CapabilityNotFoundException;
import com.vijayalaxmigears.managementsystem.vendor.exception.VendorNotFoundException;

import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorResponseDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.modelmapper.ModelMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VendorCapabilityServiceImpl implements VendorCapabilityService {

    private final VendorCapabilityRepository vendorCapabilityRepository;

    private final VendorRepository vendorRepository;

    private final CapabilityRepository capabilityRepository;

    private final ModelMapper modelMapper;

    // --------------------------------------------------
    // ASSIGN CAPABILITY TO VENDOR
    // --------------------------------------------------

    @Override
    public VendorCapabilityResponseDTO assignCapability(
            Long vendorId,
            Long capabilityId) {

        log.info(
                "Assigning capability {} to vendor {}",
                capabilityId,
                vendorId
        );

        Vendor vendor = getVendorOrThrow(vendorId);

        Capability capability = getCapabilityOrThrow(capabilityId);

        // Vendor must be active
        if (vendor.getStatus() != VendorStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Cannot assign capabilities to an inactive vendor"
            );
        }

        // Capability must be active
        if (capability.getStatus() != CapabilityStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Cannot assign an inactive capability"
            );
        }

        // Prevent duplicate assignments
        if (vendorCapabilityRepository
                .existsByVendor_IdAndCapability_Id(
                        vendorId,
                        capabilityId
                )) {

            log.warn(
                    "Duplicate assignment attempt. Vendor: {}, Capability: {}",
                    vendorId,
                    capabilityId
            );

            throw new VendorCapabilityAlreadyExistsException(
                    vendorId,
                    capabilityId
            );
        }

        VendorCapability assignment = VendorCapability.builder()
                .vendor(vendor)
                .capability(capability)
                .build();

        VendorCapability savedAssignment =
                vendorCapabilityRepository.save(assignment);

        log.info(
                "Capability assigned successfully. Assignment ID: {}",
                savedAssignment.getId()
        );

        return toResponse(savedAssignment);
    }

    // --------------------------------------------------
    // REMOVE CAPABILITY FROM VENDOR
    // --------------------------------------------------

    @Override
    public void removeCapability(Long vendorId, Long capabilityId) {

        log.info(
                "Removing capability {} from vendor {}",
                capabilityId,
                vendorId
        );

        getVendorOrThrow(vendorId);

        getCapabilityOrThrow(capabilityId);

        VendorCapability assignment = vendorCapabilityRepository
                .findByVendor_IdAndCapability_Id(
                        vendorId,
                        capabilityId
                )
                .orElseThrow(() -> {

                    log.warn(
                            "Assignment not found. Vendor: {}, Capability: {}",
                            vendorId,
                            capabilityId
                    );

                    return new VendorCapabilityNotFoundException(
                            vendorId,
                            capabilityId
                    );
                });

        vendorCapabilityRepository.delete(assignment);

        log.info(
                "Capability assignment removed. Vendor: {}, Capability: {}",
                vendorId,
                capabilityId
        );
    }

    // --------------------------------------------------
    // GET CAPABILITIES ASSIGNED TO A VENDOR
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CapabilityResponseDTO> getVendorCapabilities(Long vendorId) {

        log.info("Retrieving capabilities for vendor: {}", vendorId);

        getVendorOrThrow(vendorId);

        return vendorCapabilityRepository.findAllByVendor_Id(vendorId)
                .stream()
                .map(assignment ->
                        modelMapper.map(
                                assignment.getCapability(),
                                CapabilityResponseDTO.class
                        )
                )
                .toList();
    }

    // --------------------------------------------------
    // GET VENDORS PROVIDING A CAPABILITY
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<VendorResponseDTO> getVendorsByCapability(
            Long capabilityId) {

        log.info(
                "Retrieving vendors for capability: {}",
                capabilityId
        );

        getCapabilityOrThrow(capabilityId);

        return vendorCapabilityRepository
                .findAllByCapability_Id(capabilityId)
                .stream()
                .map(assignment ->
                        modelMapper.map(
                                assignment.getVendor(),
                                VendorResponseDTO.class
                        )
                )
                .toList();
    }

    // --------------------------------------------------
    // GET ALL ASSIGNMENTS FOR A VENDOR
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<VendorCapabilityResponseDTO> getVendorAssignments(
            Long vendorId) {

        log.info(
                "Retrieving all capability assignments for vendor: {}",
                vendorId
        );

        getVendorOrThrow(vendorId);

        return vendorCapabilityRepository.findAllByVendor_Id(vendorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // --------------------------------------------------
    // CHECK WHETHER VENDOR HAS CAPABILITY
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public boolean hasCapability(
            Long vendorId,
            Long capabilityId) {

        log.debug(
                "Checking capability assignment. Vendor: {}, Capability: {}",
                vendorId,
                capabilityId
        );

        getVendorOrThrow(vendorId);

        getCapabilityOrThrow(capabilityId);

        return vendorCapabilityRepository
                .existsByVendor_IdAndCapability_Id(
                        vendorId,
                        capabilityId
                );
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private Vendor getVendorOrThrow(Long vendorId) {

        return vendorRepository.findById(vendorId)
                .orElseThrow(() -> {
                    log.warn("Vendor not found with ID: {}", vendorId);
                    return new VendorNotFoundException(vendorId);
                });
    }

    private Capability getCapabilityOrThrow(Long capabilityId) {

        return capabilityRepository.findById(capabilityId)
                .orElseThrow(() -> {
                    log.warn(
                            "Capability not found with ID: {}",
                            capabilityId
                    );

                    return new CapabilityNotFoundException(capabilityId);
                });
    }

    private VendorCapabilityResponseDTO toResponse(
            VendorCapability assignment) {

        return VendorCapabilityResponseDTO.builder()
                .id(assignment.getId())
                .vendorId(assignment.getVendor().getId())
                .vendorShopName(assignment.getVendor().getShopName())
                .capabilityId(assignment.getCapability().getId())
                .capabilityName(
                        assignment.getCapability().getCapabilityName()
                )
                .createdAt(assignment.getCreatedAt())
                .build();
    }
}