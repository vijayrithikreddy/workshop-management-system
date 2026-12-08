package com.vijayalaxmigears.managementsystem.item.itemprocess.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class ItemProcessRequestDto {

    @NotNull(message = "Process ID is required")
    private Long processId;

    @Positive(message = "Planned sequence must be positive")
    private Integer plannedSequence;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}