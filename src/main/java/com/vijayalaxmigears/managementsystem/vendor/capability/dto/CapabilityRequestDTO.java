package com.vijayalaxmigears.managementsystem.vendor.capability.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapabilityRequestDTO {

    @NotBlank(message = "Capability name is required")
    @Size(max = 100, message = "Capability name must not exceed 100 characters")
    private String capabilityName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}