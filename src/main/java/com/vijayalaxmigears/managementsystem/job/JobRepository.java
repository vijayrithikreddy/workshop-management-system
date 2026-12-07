
package com.vijayalaxmigears.managementsystem.job;

import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    Optional<Job> findByJobNumber(String jobNumber);

    boolean existsByJobNumber(String jobNumber);

    List<Job> findByCustomerId(Long customerId);

    List<Job> findByStatus(JobStatus status);

    List<Job> findByCustomerIdAndStatus(Long customerId, JobStatus status);

    List<Job> findByJobDateBetween(LocalDate startDate, LocalDate endDate);

    List<Job> findByJobNumberContainingIgnoreCase(String query);

    List<Job> findAllByOrderByCreatedAtDesc();

    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);

    List<Job> findByStatusNotInOrderByCreatedAtDesc(List<JobStatus> statuses);

    // Database-backed yearly Job number counter.

    @Modifying
    @Query(value = """
        INSERT IGNORE INTO job_number_sequences (year, next_value)
        VALUES (:year, 0)
        """, nativeQuery = true)
    int initializeYearlyCounter(@Param("year") int year);

    @Modifying
    @Query(value = """
        UPDATE job_number_sequences
        SET next_value = LAST_INSERT_ID(next_value + 1)
        WHERE year = :year
        """, nativeQuery = true)
    int incrementYearlyCounter(@Param("year") int year);

    @Query(value = "SELECT LAST_INSERT_ID()", nativeQuery = true)
    Long getGeneratedSequenceValue();
}
