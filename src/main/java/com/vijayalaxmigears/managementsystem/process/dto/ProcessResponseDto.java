package com.vijayalaxmigears.managementsystem.process.dto;

import com.vijayalaxmigears.managementsystem.process.enums.ProcessStatus;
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
public class ProcessResponseDto {

    private Long id;

    private String name;

    private String description;

    private ProcessStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}