
package com.vijayalaxmigears.managementsystem.job.dto;

import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;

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
public class JobStatusUpdateDTO {

    @NotNull(message = "Job status is required")
    private JobStatus status;
}
