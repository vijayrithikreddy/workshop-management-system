package com.vijayalaxmigears.managementsystem.item.itemprocess.dto;

import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ExecutionType;
import jakarta.validation.constraints.NotNull;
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
public class AddProcessToFlowRequestDto {

    @NotNull(message = "Execution type is required")
    private ExecutionType executionType;

    private Long vendorId;
}