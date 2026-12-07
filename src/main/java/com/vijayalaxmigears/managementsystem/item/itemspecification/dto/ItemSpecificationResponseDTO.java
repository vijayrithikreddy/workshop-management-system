package com.vijayalaxmigears.managementsystem.item.itemspecification.dto;

import com.vijayalaxmigears.managementsystem.item.itemspecification.enums.SpecificationCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemSpecificationResponseDTO {

    private Long id;

    private Long itemId;

    private String parameterName;

    private String parameterValue;

    private String unit;

    private SpecificationCategory category;

    private Integer displayOrder;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
