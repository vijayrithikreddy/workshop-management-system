package com.vijayalaxmigears.managementsystem.vendor;

import com.vijayalaxmigears.managementsystem.vendor.dto.VendorRequestDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorUpdateDTO;

import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    // --------------------------------------------------
    // CREATE VENDOR
    // POST /api/vendors
    // --------------------------------------------------

    @PostMapping
    public ResponseEntity<VendorResponseDTO> createVendor(
            @Valid @RequestBody VendorRequestDTO requestDTO) {

        VendorResponseDTO response = vendorService.createVendor(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // --------------------------------------------------
    // GET ALL VENDORS
    // GET /api/vendors
    // --------------------------------------------------

    @GetMapping
    public ResponseEntity<List<VendorResponseDTO>> getAllVendors() {

        return ResponseEntity.ok(vendorService.getAllVendors());
    }

    // --------------------------------------------------
    // GET VENDOR BY ID
    // GET /api/vendors/{id}
    // --------------------------------------------------

    @GetMapping("/{id}")
    public ResponseEntity<VendorResponseDTO> getVendorById(
            @PathVariable Long id) {

        return ResponseEntity.ok(vendorService.getVendorById(id));
    }

    // --------------------------------------------------
    // UPDATE VENDOR
    // PUT /api/vendors/{id}
    // --------------------------------------------------

    @PutMapping("/{id}")
    public ResponseEntity<VendorResponseDTO> updateVendor(
            @PathVariable Long id,
            @Valid @RequestBody VendorUpdateDTO updateDTO) {

        return ResponseEntity.ok(
                vendorService.updateVendor(id, updateDTO)
        );
    }

    // --------------------------------------------------
    // UPDATE VENDOR STATUS
    // PATCH /api/vendors/{id}/status?status=INACTIVE
    // --------------------------------------------------

    @PatchMapping("/{id}/status")
    public ResponseEntity<VendorResponseDTO> updateVendorStatus(
            @PathVariable Long id,
            @RequestParam VendorStatus status) {

        return ResponseEntity.ok(
                vendorService.updateVendorStatus(id, status)
        );
    }

    // --------------------------------------------------
    // SEARCH VENDORS
    // GET /api/vendors/search?query=...
    // --------------------------------------------------

    @GetMapping("/search")
    public ResponseEntity<List<VendorResponseDTO>> searchVendors(
            @RequestParam(required = false, defaultValue = "") String query) {

        return ResponseEntity.ok(vendorService.searchVendors(query));
    }

    // --------------------------------------------------
    // FILTER VENDORS BY STATUS
    // GET /api/vendors/status/{status}
    // --------------------------------------------------

    @GetMapping("/status/{status}")
    public ResponseEntity<List<VendorResponseDTO>> getVendorsByStatus(
            @PathVariable VendorStatus status) {

        return ResponseEntity.ok(
                vendorService.getVendorsByStatus(status)
        );
    }
}