
package com.vijayalaxmigears.managementsystem.job.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequestDTO {

    private Long customerId;

    private LocalDate jobDate;

    private LocalDate expectedDeliveryDate;

    @Builder.Default
    @DecimalMin(
            value = "0.00",
            message = "Discount amount cannot be negative"
    )
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Size(
            max = 2000,
            message = "Notes cannot exceed 2000 characters"
    )
    private String notes;
}
