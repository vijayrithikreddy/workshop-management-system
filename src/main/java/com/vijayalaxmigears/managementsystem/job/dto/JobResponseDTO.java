
package com.vijayalaxmigears.managementsystem.job.dto;

import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponseDTO {

    private Long id;

    private String jobNumber;

    private Long customerId;

    private String customerName;

    private String customerMobileNumber;

    private LocalDate jobDate;

    private LocalDate expectedDeliveryDate;

    private BigDecimal discountAmount;

    private JobStatus status;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
