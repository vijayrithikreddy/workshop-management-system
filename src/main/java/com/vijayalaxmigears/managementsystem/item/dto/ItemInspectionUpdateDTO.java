
package com.vijayalaxmigears.managementsystem.item.dto;

import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class ItemInspectionUpdateDTO {

    @NotNull(message = "Inspection status is required")
    private InspectionStatus inspectionStatus;

    private LocalDate inspectionDate;

    @Size(max = 100, message = "Inspector name cannot exceed 100 characters")
    private String inspectedBy;

    @Size(max = 1000, message = "Inspection remarks cannot exceed 1000 characters")
    private String inspectionRemarks;

    @Builder
    public ItemInspectionUpdateDTO(
            InspectionStatus inspectionStatus,
            LocalDate inspectionDate,
            String inspectedBy,
            String inspectionRemarks
    ) {
        this.inspectionStatus = inspectionStatus;
        this.inspectionDate = inspectionDate;
        this.inspectedBy = inspectedBy;
        this.inspectionRemarks = inspectionRemarks;
    }
}
