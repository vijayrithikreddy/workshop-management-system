
package com.vijayalaxmigears.managementsystem.job;

import com.vijayalaxmigears.managementsystem.job.dto.JobRequestDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobResponseDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobStatusUpdateDTO;
import com.vijayalaxmigears.managementsystem.job.dto.JobUpdateDTO;

import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    // Create Draft Job

    @PostMapping("/drafts")
    public ResponseEntity<JobResponseDTO> createDraft(
            @Valid @RequestBody JobRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(jobService.createDraft(request));
    }

    // Update Draft Job

    @PutMapping("/{id}/draft")
    public ResponseEntity<JobResponseDTO> updateDraft(
            @PathVariable Long id,
            @Valid @RequestBody JobUpdateDTO request) {

        return ResponseEntity.ok(
                jobService.updateDraft(id, request)
        );
    }

    // Register Job

    @PatchMapping("/{id}/register")
    public ResponseEntity<JobResponseDTO> registerJob(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                jobService.registerJob(id)
        );
    }

    // Get All Jobs

    @GetMapping
    public ResponseEntity<List<JobResponseDTO>> getAllJobs() {

        return ResponseEntity.ok(
                jobService.getAllJobs()
        );
    }

    // Get Job By ID

    @GetMapping("/{id}")
    public ResponseEntity<JobResponseDTO> getJobById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                jobService.getJobById(id)
        );
    }

    // Get Job By Job Number

    @GetMapping("/number/{jobNumber}")
    public ResponseEntity<JobResponseDTO> getJobByNumber(
            @PathVariable String jobNumber) {

        return ResponseEntity.ok(
                jobService.getJobByNumber(jobNumber)
        );
    }

    // Get Jobs By Customer

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<JobResponseDTO>> getJobsByCustomer(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                jobService.getJobsByCustomer(customerId)
        );
    }

    // Get Jobs By Status

    @GetMapping("/status/{status}")
    public ResponseEntity<List<JobResponseDTO>> getJobsByStatus(
            @PathVariable JobStatus status) {

        return ResponseEntity.ok(
                jobService.getJobsByStatus(status)
        );
    }

    // Get Draft Jobs

    @GetMapping("/drafts")
    public ResponseEntity<List<JobResponseDTO>> getDraftJobs() {

        return ResponseEntity.ok(
                jobService.getDraftJobs()
        );
    }

    // Get Active Jobs

    @GetMapping("/active")
    public ResponseEntity<List<JobResponseDTO>> getActiveJobs() {

        return ResponseEntity.ok(
                jobService.getActiveJobs()
        );
    }

    // Search Jobs By Job Number

    @GetMapping("/search")
    public ResponseEntity<List<JobResponseDTO>> searchJobs(
            @RequestParam(name = "query", required = false) String query) {

        return ResponseEntity.ok(
                jobService.searchJobs(query)
        );
    }

    // Update Job Status

    @PatchMapping("/{id}/status")
    public ResponseEntity<JobResponseDTO> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody JobStatusUpdateDTO request) {

        return ResponseEntity.ok(
                jobService.updateJobStatus(id, request)
        );
    }

    // Cancel Job

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<JobResponseDTO> cancelJob(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                jobService.cancelJob(id)
        );
    }
}
