
package com.vijayalaxmigears.managementsystem.job;

import com.vijayalaxmigears.managementsystem.job.dto.JobRequestDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobStatusUpdateDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobUpdateDTO;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface JobService {

    // Job creation and registration
    JobResponseDTO createDraft(JobRequestDTO request);

    JobResponseDTO registerJob(Long jobId);

    JobResponseDTO updateDraft(Long jobId, JobUpdateDTO request);

    // Job retrieval
    List<JobResponseDTO> getAllJobs();

    JobResponseDTO getJobById(Long jobId);

    JobResponseDTO getJobByNumber(String jobNumber);

    List<JobResponseDTO> getJobsByCustomer(Long customerId);

    List<JobResponseDTO> getJobsByStatus(JobStatus status);

    List<JobResponseDTO> getJobsByCustomerAndStatus(
            Long customerId, JobStatus status);

    List<JobResponseDTO> getJobsByDateRange(
            LocalDate startDate, LocalDate endDate);

    List<JobResponseDTO> searchJobs(String query);

    List<JobResponseDTO> getDraftJobs();

    List<JobResponseDTO> getActiveJobs();

    // Job operations
    JobResponseDTO updateJobStatus(
            Long jobId, JobStatusUpdateDTO request);

    JobResponseDTO cancelJob(Long jobId);

    // Pricing information
    Map<String, BigDecimal> getPricingInformation(Long jobId);
}
