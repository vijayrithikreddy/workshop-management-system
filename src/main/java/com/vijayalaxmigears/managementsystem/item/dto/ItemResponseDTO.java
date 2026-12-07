
package com.vijayalaxmigears.managementsystem.item.dto;

import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;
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
@Builder
public class ItemResponseDTO {

    private Long id;

    private Long jobId;

    private String itemName;

    private GearType gearType;

    private Integer quantity;

    private BigDecimal unitPrice;

    private MaterialType materialType;

    private String otherMaterialDescription;

    private InspectionStatus inspectionStatus;

    private LocalDate inspectionDate;

    private String inspectedBy;

    private String inspectionRemarks;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Builder
    public ItemResponseDTO(
            Long id,
            Long jobId,
            String itemName,
            GearType gearType,
            Integer quantity,
            BigDecimal unitPrice,
            MaterialType materialType,
            String otherMaterialDescription,
            InspectionStatus inspectionStatus,
            LocalDate inspectionDate,
            String inspectedBy,
            String inspectionRemarks,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.jobId = jobId;
        this.itemName = itemName;
        this.gearType = gearType;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.materialType = materialType;
        this.otherMaterialDescription = otherMaterialDescription;
        this.inspectionStatus = inspectionStatus;
        this.inspectionDate = inspectionDate;
        this.inspectedBy = inspectedBy;
        this.inspectionRemarks = inspectionRemarks;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
