package com.vijayalaxmigears.managementsystem.vendor.dto;

import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;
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
public class VendorResponseDTO {

    private Long id;

    private String shopName;

    private String contactName;

    private String contactNumber;

    private String alternateNumber;

    private String address;

    private VendorStatus status;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}