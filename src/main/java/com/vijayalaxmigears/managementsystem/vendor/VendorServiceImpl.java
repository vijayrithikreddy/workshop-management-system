package com.vijayalaxmigears.managementsystem.vendor;

import com.vijayalaxmigears.managementsystem.vendor.dto.VendorRequestDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorUpdateDTO;
import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;
import com.vijayalaxmigears.managementsystem.vendor.exception.VendorNotFoundException;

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
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final ModelMapper modelMapper;

    // --------------------------------------------------
    // CREATE VENDOR
    // --------------------------------------------------

    @Override
    public VendorResponseDTO createVendor(VendorRequestDTO requestDTO) {

        log.info("Creating new vendor");

        Vendor vendor = modelMapper.map(requestDTO, Vendor.class);

        // Default status
        vendor.setStatus(VendorStatus.ACTIVE);

        Vendor savedVendor = vendorRepository.save(vendor);

        log.info("Vendor created successfully with ID: {}", savedVendor.getId());

        return modelMapper.map(savedVendor, VendorResponseDTO.class);
    }

    // --------------------------------------------------
    // GET ALL VENDORS
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<VendorResponseDTO> getAllVendors() {

        log.info("Retrieving all vendors");

        return vendorRepository.findAll()
                .stream()
                .map(vendor -> modelMapper.map(vendor, VendorResponseDTO.class))
                .toList();
    }

    // --------------------------------------------------
    // GET VENDOR BY ID
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public VendorResponseDTO getVendorById(Long id) {

        log.info("Retrieving vendor with ID: {}", id);

        Vendor vendor = getVendorOrThrow(id);

        return modelMapper.map(vendor, VendorResponseDTO.class);
    }

    // --------------------------------------------------
    // UPDATE VENDOR
    // --------------------------------------------------

    @Override
    public VendorResponseDTO updateVendor(Long id, VendorUpdateDTO updateDTO) {

        log.info("Updating vendor with ID: {}", id);

        Vendor existingVendor = getVendorOrThrow(id);

        // Full update: optional null values are allowed to clear fields.
        // ID, createdAt, updatedAt and status are not present in the DTO.
        modelMapper.map(updateDTO, existingVendor);

        Vendor updatedVendor = vendorRepository.save(existingVendor);

        log.info("Vendor updated successfully with ID: {}", id);

        return modelMapper.map(updatedVendor, VendorResponseDTO.class);
    }

    // --------------------------------------------------
    // UPDATE VENDOR STATUS
    // --------------------------------------------------

    @Override
    public VendorResponseDTO updateVendorStatus(Long id, VendorStatus status) {

        log.info("Updating status for vendor ID: {}", id);

        Vendor vendor = getVendorOrThrow(id);

        vendor.setStatus(status);

        Vendor updatedVendor = vendorRepository.save(vendor);

        log.info(
                "Vendor status updated successfully. ID: {}, Status: {}",
                id,
                status
        );

        return modelMapper.map(updatedVendor, VendorResponseDTO.class);
    }

    // --------------------------------------------------
    // SEARCH VENDORS
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<VendorResponseDTO> searchVendors(String query) {

        log.info("Searching vendors");

        if (query == null || query.isBlank()) {
            log.debug("Empty search query. Returning all vendors");
            return getAllVendors();
        }

        String searchQuery = query.trim();

        log.debug("Vendor search query length: {}", searchQuery.length());

        List<Vendor> vendors =
                vendorRepository
                        .findByShopNameContainingIgnoreCaseOrContactNumberContaining(
                                searchQuery,
                                searchQuery
                        );

        return vendors.stream()
                .map(vendor -> modelMapper.map(vendor, VendorResponseDTO.class))
                .toList();
    }

    // --------------------------------------------------
    // FILTER VENDORS BY STATUS
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<VendorResponseDTO> getVendorsByStatus(VendorStatus status) {

        log.info("Filtering vendors by status: {}", status);

        return vendorRepository.findByStatus(status)
                .stream()
                .map(vendor -> modelMapper.map(vendor, VendorResponseDTO.class))
                .toList();
    }

    // --------------------------------------------------
    // COMMON HELPER METHOD
    // --------------------------------------------------

    private Vendor getVendorOrThrow(Long id) {

        return vendorRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Vendor not found with ID: {}", id);
                    return new VendorNotFoundException(id);
                });
    }
}