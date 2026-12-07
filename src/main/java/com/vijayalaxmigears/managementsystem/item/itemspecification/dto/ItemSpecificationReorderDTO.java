package com.vijayalaxmigears.managementsystem.item.itemspecification.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemSpecificationReorderDTO {

    @NotEmpty(message = "At least one specification is required")
    @Valid
    private List<SpecificationOrderEntry> specifications;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SpecificationOrderEntry {

        @NotNull(message = "Specification ID is required")
        private Long specificationId;

        @NotNull(message = "Display order is required")
        @PositiveOrZero(message = "Display order cannot be negative")
        private Integer displayOrder;
    }
}
