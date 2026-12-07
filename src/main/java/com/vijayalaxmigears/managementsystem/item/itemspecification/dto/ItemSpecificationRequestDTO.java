package com.vijayalaxmigears.managementsystem.item.itemspecification.dto;

import com.vijayalaxmigears.managementsystem.item.itemspecification.enums.SpecificationCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemSpecificationRequestDTO {

    @NotBlank(message = "Parameter name is required")
    @Size(max = 100, message = "Parameter name cannot exceed 100 characters")
    private String parameterName;

    @NotBlank(message = "Parameter value is required")
    @Size(max = 255, message = "Parameter value cannot exceed 255 characters")
    private String parameterValue;

    @Size(max = 30, message = "Unit cannot exceed 30 characters")
    private String unit;

    @NotNull(message = "Specification category is required")
    private SpecificationCategory category;

    @PositiveOrZero(message = "Display order cannot be negative")
    private Integer displayOrder;
}
