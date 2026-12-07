package com.vijayalaxmigears.managementsystem.vendor.capability.assignment.dto;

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
public class VendorCapabilityResponseDTO {

    private Long id;

    private Long vendorId;

    private String vendorShopName;

    private Long capabilityId;

    private String capabilityName;

    private LocalDateTime createdAt;
}