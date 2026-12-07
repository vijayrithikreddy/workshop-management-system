package com.vijayalaxmigears.managementsystem.vendor.capability;

import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityRequestDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityUpdateDTO;

import com.vijayalaxmigears.managementsystem.vendor.capability.enums.CapabilityStatus;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/capabilities")
@RequiredArgsConstructor
public class CapabilityController {

    private final CapabilityService capabilityService;

    @PostMapping
    public ResponseEntity<CapabilityResponseDTO> createCapability(
            @Valid @RequestBody CapabilityRequestDTO requestDTO) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(capabilityService.createCapability(requestDTO));
    }

    @GetMapping
    public ResponseEntity<List<CapabilityResponseDTO>> getAllCapabilities() {

        return ResponseEntity.ok(
                capabilityService.getAllCapabilities()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CapabilityResponseDTO> getCapabilityById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                capabilityService.getCapabilityById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<CapabilityResponseDTO> updateCapability(
            @PathVariable Long id,
            @Valid @RequestBody CapabilityUpdateDTO updateDTO) {

        return ResponseEntity.ok(
                capabilityService.updateCapability(id, updateDTO)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CapabilityResponseDTO> updateCapabilityStatus(
            @PathVariable Long id,
            @RequestParam CapabilityStatus status) {

        return ResponseEntity.ok(
                capabilityService.updateCapabilityStatus(id, status)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<CapabilityResponseDTO>> searchCapabilities(
            @RequestParam(required = false, defaultValue = "") String query) {

        return ResponseEntity.ok(
                capabilityService.searchCapabilities(query)
        );
    }

    @GetMapping("/active")
    public ResponseEntity<List<CapabilityResponseDTO>> getActiveCapabilities() {

        return ResponseEntity.ok(
                capabilityService.getActiveCapabilities()
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<CapabilityResponseDTO>> getCapabilitiesByStatus(
            @PathVariable CapabilityStatus status) {

        return ResponseEntity.ok(
                capabilityService.getCapabilitiesByStatus(status)
        );
    }
}