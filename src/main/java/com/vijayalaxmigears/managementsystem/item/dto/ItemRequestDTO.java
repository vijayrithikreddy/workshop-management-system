
package com.vijayalaxmigears.managementsystem.item.dto;

import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class ItemRequestDTO {

    @NotNull(message = "Job ID is required")
    private Long jobId;

    @Size(max = 150, message = "Item name cannot exceed 150 characters")
    private String itemName;

    private GearType gearType;

    @Min(value = 1, message = "Quantity must be greater than zero")
    private Integer quantity;

    @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
    private BigDecimal unitPrice;

    private MaterialType materialType;

    @Size(max = 150, message = "Material description cannot exceed 150 characters")
    private String otherMaterialDescription;

    @Builder
    public ItemRequestDTO(
            Long jobId,
            String itemName,
            GearType gearType,
            Integer quantity,
            BigDecimal unitPrice,
            MaterialType materialType,
            String otherMaterialDescription
    ) {
        this.jobId = jobId;
        this.itemName = itemName;
        this.gearType = gearType;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.materialType = materialType;
        this.otherMaterialDescription = otherMaterialDescription;
    }
}
