package com.vijayalaxmigears.managementsystem.vendor.capability.assignment;

import com.vijayalaxmigears.managementsystem.vendor.capability.assignment.dto.VendorCapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.dto.VendorResponseDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VendorCapabilityController {

    private final VendorCapabilityService vendorCapabilityService;

    // --------------------------------------------------
    // ASSIGN CAPABILITY
    // POST /api/vendors/{vendorId}/capabilities/{capabilityId}
    // --------------------------------------------------

    @PostMapping("/vendors/{vendorId}/capabilities/{capabilityId}")
    public ResponseEntity<VendorCapabilityResponseDTO> assignCapability(
            @PathVariable Long vendorId,
            @PathVariable Long capabilityId) {

        VendorCapabilityResponseDTO response =
                vendorCapabilityService.assignCapability(
                        vendorId,
                        capabilityId
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // --------------------------------------------------
    // REMOVE CAPABILITY
    // DELETE /api/vendors/{vendorId}/capabilities/{capabilityId}
    // --------------------------------------------------

    @DeleteMapping("/vendors/{vendorId}/capabilities/{capabilityId}")
    public ResponseEntity<Void> removeCapability(
            @PathVariable Long vendorId,
            @PathVariable Long capabilityId) {

        vendorCapabilityService.removeCapability(
                vendorId,
                capabilityId
        );

        return ResponseEntity.noContent().build();
    }

    // --------------------------------------------------
    // GET VENDOR CAPABILITIES
    // GET /api/vendors/{vendorId}/capabilities
    // --------------------------------------------------

    @GetMapping("/vendors/{vendorId}/capabilities")
    public ResponseEntity<List<CapabilityResponseDTO>> getVendorCapabilities(
            @PathVariable Long vendorId) {

        return ResponseEntity.ok(
                vendorCapabilityService.getVendorCapabilities(vendorId)
        );
    }

    // --------------------------------------------------
    // GET ALL VENDOR ASSIGNMENTS
    // GET /api/vendors/{vendorId}/capabilities/assignments
    // --------------------------------------------------

    @GetMapping("/vendors/{vendorId}/capabilities/assignments")
    public ResponseEntity<List<VendorCapabilityResponseDTO>> getVendorAssignments(
            @PathVariable Long vendorId) {

        return ResponseEntity.ok(
                vendorCapabilityService.getVendorAssignments(vendorId)
        );
    }

    // --------------------------------------------------
    // GET VENDORS BY CAPABILITY
    // GET /api/capabilities/{capabilityId}/vendors
    // --------------------------------------------------

    @GetMapping("/capabilities/{capabilityId}/vendors")
    public ResponseEntity<List<VendorResponseDTO>> getVendorsByCapability(
            @PathVariable Long capabilityId) {

        return ResponseEntity.ok(
                vendorCapabilityService.getVendorsByCapability(capabilityId)
        );
    }

    // --------------------------------------------------
    // CHECK ASSIGNMENT
    // GET /api/vendors/{vendorId}/capabilities/{capabilityId}/exists
    // --------------------------------------------------

    @GetMapping(
        "/vendors/{vendorId}/capabilities/{capabilityId}/exists"
    )
    public ResponseEntity<Boolean> hasCapability(
            @PathVariable Long vendorId,
            @PathVariable Long capabilityId) {

        return ResponseEntity.ok(
                vendorCapabilityService.hasCapability(
                        vendorId,
                        capabilityId
                )
        );
    }
}