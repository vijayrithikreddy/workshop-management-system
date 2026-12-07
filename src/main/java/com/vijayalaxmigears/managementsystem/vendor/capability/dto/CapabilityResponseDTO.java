package com.vijayalaxmigears.managementsystem.vendor.capability.dto;

import com.vijayalaxmigears.managementsystem.vendor.capability.enums.CapabilityStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapabilityResponseDTO {

    private Long id;

    private String capabilityName;

    private String description;

    private CapabilityStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}