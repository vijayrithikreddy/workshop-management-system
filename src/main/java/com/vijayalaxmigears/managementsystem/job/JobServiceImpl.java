
package com.vijayalaxmigears.managementsystem.job;

import com.vijayalaxmigears.managementsystem.customer.Customer;
import com.vijayalaxmigears.managementsystem.customer.CustomerRepository;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.job.dto.JobRequestDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobStatusUpdateDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobUpdateDTO;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import com.vijayalaxmigears.managementsystem.job.exception.DuplicateJobNumberException;
import com.vijayalaxmigears.managementsystem.job.exception.InvalidJobOperationException;
import com.vijayalaxmigears.managementsystem.job.exception.JobNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    private static final List<JobStatus> ACTIVE_EXCLUDED_STATUSES =
            List.of(
                    JobStatus.DRAFT,
                    JobStatus.COMPLETED,
                    JobStatus.CANCELLED
            );

    private static final Map<JobStatus, Set<JobStatus>> ALLOWED_TRANSITIONS =
            Map.of(
                    JobStatus.PENDING,
                    EnumSet.of(
                            JobStatus.IN_PROGRESS,
                            JobStatus.CANCELLED
                    ),

                    JobStatus.IN_PROGRESS,
                    EnumSet.of(
                            JobStatus.PARTIALLY_COMPLETED,
                            JobStatus.COMPLETED,
                            JobStatus.CANCELLED
                    ),

                    JobStatus.PARTIALLY_COMPLETED,
                    EnumSet.of(
                            JobStatus.COMPLETED,
                            JobStatus.CANCELLED
                    )
            );

    // 1. Create Draft Job

    @Override
    @Transactional
    public JobResponseDTO createDraft(JobRequestDTO request) {

        log.info("Creating draft Job");

        Job job = modelMapper.map(request, Job.class);

        job.setId(null);
        job.setJobNumber(null);
        job.setStatus(JobStatus.DRAFT);

        if (request.getCustomerId() != null) {
            job.setCustomer(findCustomer(request.getCustomerId()));
        } else {
            job.setCustomer(null);
        }

        if (job.getDiscountAmount() == null) {
            job.setDiscountAmount(BigDecimal.ZERO);
        }

        Job saved = jobRepository.save(job);

        log.info("Draft Job created with ID {}", saved.getId());

        return toResponse(saved);
    }

    // 2. Register Job

    @Override
    @Transactional
    public JobResponseDTO registerJob(Long jobId) {

        Job job = findJob(jobId);

        if (job.getStatus() != JobStatus.DRAFT) {
            throw invalid("Only draft Jobs can be registered");
        }

        if (job.getCustomer() == null) {
            throw invalid("A customer must be selected before registration");
        }

        if (job.getJobDate() == null) {
            throw invalid("Job date is required before registration");
        }

        if (job.getExpectedDeliveryDate() == null) {
            throw invalid("Expected delivery date is required before registration");
        }

        if (job.getExpectedDeliveryDate().isBefore(job.getJobDate())) {
            throw invalid(
                    "Expected delivery date cannot be earlier than job date"
            );
        }

        if (job.getDiscountAmount() == null ||
                job.getDiscountAmount().signum() < 0) {
            throw invalid("Discount amount cannot be negative or null");
        }

        /*
         * ITEM INTEGRATION PENDING:
         * Once ItemRepository is implemented, verify that at least
         * one Item exists before registering this Job.
         */

        int year = job.getJobDate().getYear();

        String jobNumber = generateJobNumber(year);

        job.setJobNumber(jobNumber);
        job.setStatus(JobStatus.PENDING);

        Customer customer = job.getCustomer();

        customer.setLastJobDate(job.getJobDate());

        if (customer.getStatus() == CustomerStatus.INACTIVE) {

            customer.setStatus(CustomerStatus.ACTIVE);

            log.info(
                    "Customer {} reactivated after Job registration",
                    customer.getId()
            );
        }

        try {

            Job saved = jobRepository.save(job);

            log.info(
                    "Job {} registered successfully",
                    saved.getJobNumber()
            );

            return toResponse(saved);

        } catch (DataIntegrityViolationException exception) {

            log.warn(
                    "Duplicate Job number detected: {}",
                    jobNumber
            );

            throw new DuplicateJobNumberException(
                    "Job number already exists: " + jobNumber,
                    exception
            );
        }
    }

    // 3. Generate Job Number

    private String generateJobNumber(int year) {

        jobRepository.initializeYearlyCounter(year);

        int updated = jobRepository.incrementYearlyCounter(year);

        if (updated != 1) {
            throw new InvalidJobOperationException(
                    "Unable to allocate Job number for year " + year
            );
        }

        Long sequence = jobRepository.getGeneratedSequenceValue();

        if (sequence == null || sequence <= 0) {
            throw new InvalidJobOperationException(
                    "Unable to retrieve generated Job number"
            );
        }

        String number = "JOB-%d-%04d".formatted(year, sequence);

        log.info("Generated Job number {}", number);

        return number;
    }

    // 4. Update Draft Job

    @Override
    @Transactional
    public JobResponseDTO updateDraft(
            Long jobId,
            JobUpdateDTO request) {

        Job job = findJob(jobId);

        if (job.getStatus() != JobStatus.DRAFT) {
            throw invalid("Only draft Jobs can be updated");
        }

        // Partial update: null means leave the existing value unchanged.

        if (request.getCustomerId() != null) {
            job.setCustomer(
                    findCustomer(request.getCustomerId())
            );
        }

        if (request.getJobDate() != null) {
            job.setJobDate(request.getJobDate());
        }

        if (request.getExpectedDeliveryDate() != null) {
            job.setExpectedDeliveryDate(
                    request.getExpectedDeliveryDate()
            );
        }

        if (request.getDiscountAmount() != null) {
            job.setDiscountAmount(request.getDiscountAmount());
        }

        if (request.getNotes() != null) {
            job.setNotes(request.getNotes());
        }

        Job saved = jobRepository.save(job);

        log.info("Draft Job {} updated", jobId);

        return toResponse(saved);
    }

    // 5. Retrieve All Jobs

    @Override
    public List<JobResponseDTO> getAllJobs() {

        return toResponses(
                jobRepository.findAllByOrderByCreatedAtDesc()
        );
    }

    // 6. Retrieve Job By ID

    @Override
    public JobResponseDTO getJobById(Long jobId) {

        return toResponse(findJob(jobId));
    }

    // 7. Retrieve Job By Job Number

    @Override
    public JobResponseDTO getJobByNumber(String jobNumber) {

        Job job = jobRepository.findByJobNumber(jobNumber)
                .orElseThrow(() ->
                        new JobNotFoundException(
                                "Job not found with job number: " + jobNumber
                        )
                );

        return toResponse(job);
    }

    // 8. Retrieve Jobs By Customer

    @Override
    public List<JobResponseDTO> getJobsByCustomer(Long customerId) {

        return toResponses(
                jobRepository.findByCustomerId(customerId)
        );
    }

    // 9. Retrieve Jobs By Status

    @Override
    public List<JobResponseDTO> getJobsByStatus(JobStatus status) {

        return toResponses(
                jobRepository.findByStatus(status)
        );
    }

    // 10. Retrieve Jobs By Customer And Status

    @Override
    public List<JobResponseDTO> getJobsByCustomerAndStatus(
            Long customerId,
            JobStatus status) {

        return toResponses(
                jobRepository.findByCustomerIdAndStatus(
                        customerId,
                        status
                )
        );
    }

    // 11. Retrieve Jobs By Date Range

    @Override
    public List<JobResponseDTO> getJobsByDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null ||
                endDate == null ||
                endDate.isBefore(startDate)) {

            throw invalid("A valid Job date range must be provided");
        }

        return toResponses(
                jobRepository.findByJobDateBetween(startDate, endDate)
        );
    }

    // 12. Search Jobs

    @Override
    public List<JobResponseDTO> searchJobs(String query) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        log.debug("Searching Jobs by job number");

        return toResponses(
                jobRepository.findByJobNumberContainingIgnoreCase(
                        query.trim()
                )
        );
    }

    // 13. Retrieve Draft Jobs

    @Override
    public List<JobResponseDTO> getDraftJobs() {

        return toResponses(
                jobRepository.findByStatusOrderByCreatedAtDesc(
                        JobStatus.DRAFT
                )
        );
    }

    // 14. Retrieve Active Jobs

    @Override
    public List<JobResponseDTO> getActiveJobs() {

        return toResponses(
                jobRepository.findByStatusNotInOrderByCreatedAtDesc(
                        ACTIVE_EXCLUDED_STATUSES
                )
        );
    }

    // 15. Update Job Status

    @Override
    @Transactional
    public JobResponseDTO updateJobStatus(
            Long jobId,
            JobStatusUpdateDTO request) {

        Job job = findJob(jobId);

        JobStatus requestedStatus = request.getStatus();

        if (requestedStatus == null) {
            throw invalid("Requested Job status cannot be null");
        }

        if (requestedStatus == JobStatus.PENDING &&
                job.getStatus() == JobStatus.DRAFT) {

            throw invalid(
                    "Use registration operation to move a draft Job to PENDING"
            );
        }

        Set<JobStatus> allowed =
                ALLOWED_TRANSITIONS.getOrDefault(
                        job.getStatus(),
                        Set.of()
                );

        if (!allowed.contains(requestedStatus)) {

            throw invalid(
                    "Invalid Job status transition: " +
                            job.getStatus() + " -> " + requestedStatus
            );
        }

        job.setStatus(requestedStatus);

        Job saved = jobRepository.save(job);

        log.info(
                "Job {} status changed to {}",
                jobId,
                requestedStatus
        );

        return toResponse(saved);
    }

    // 16. Cancel Job

    @Override
    @Transactional
    public JobResponseDTO cancelJob(Long jobId) {

        Job job = findJob(jobId);

        if (job.getStatus() == JobStatus.CANCELLED) {
            throw invalid("Job is already cancelled");
        }

        if (job.getStatus() == JobStatus.COMPLETED) {
            throw invalid("A completed Job cannot be cancelled");
        }

        if (job.getStatus() == JobStatus.DRAFT) {

            job.setStatus(JobStatus.CANCELLED);

        } else if (
                ALLOWED_TRANSITIONS
                        .getOrDefault(job.getStatus(), Set.of())
                        .contains(JobStatus.CANCELLED)
        ) {

            job.setStatus(JobStatus.CANCELLED);

        } else {

            throw invalid(
                    "This Job cannot be cancelled in its current state"
            );
        }

        Job saved = jobRepository.save(job);

        log.info("Job {} cancelled", jobId);

        return toResponse(saved);
    }

    // 17. Pricing Information

    @Override
    public Map<String, BigDecimal> getPricingInformation(Long jobId) {

        Job job = findJob(jobId);

        /*
         * Item and CustomerPayment modules are not implemented yet.
         * Therefore, only the stored discount is available here.
         */

        return Map.of(
                "discountAmount",
                job.getDiscountAmount() == null
                        ? BigDecimal.ZERO
                        : job.getDiscountAmount()
        );
    }

    // Helper Methods

    private Job findJob(Long jobId) {

        return jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new JobNotFoundException(
                                "Job not found with ID: " + jobId
                        )
                );
    }

    private Customer findCustomer(Long customerId) {

        return customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new InvalidJobOperationException(
                                "Customer not found with ID: " + customerId
                        )
                );
    }

    private JobResponseDTO toResponse(Job job) {

        JobResponseDTO response =
                modelMapper.map(job, JobResponseDTO.class);

        if (job.getCustomer() != null) {

            response.setCustomerId(job.getCustomer().getId());

            response.setCustomerName(
                    job.getCustomer().getName()
            );

            response.setCustomerMobileNumber(
                    job.getCustomer().getMobileNumber()
            );
        }

        return response;
    }

    private List<JobResponseDTO> toResponses(List<Job> jobs) {

        return jobs.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private InvalidJobOperationException invalid(String message) {

        log.warn("Invalid Job operation: {}", message);

        return new InvalidJobOperationException(message);
    }
}
