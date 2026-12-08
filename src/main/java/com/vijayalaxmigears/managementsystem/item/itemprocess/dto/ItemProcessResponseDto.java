package com.vijayalaxmigears.managementsystem.item.itemprocess.dto;

import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ExecutionType;
import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ItemProcessStatus;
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
public class ItemProcessResponseDto {

    private Long id;

    private Long itemId;

    private Long processId;

    private String processName;

    private Integer plannedSequence;

    private Boolean addedToFlow;

    private Integer actualSequence;

    private ExecutionType executionType;

    private Long vendorId;

    private String vendorName;

    private ItemProcessStatus status;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}