
package com.vijayalaxmigears.managementsystem.job;

import com.vijayalaxmigears.managementsystem.customer.Customer;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "jobs",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_jobs_job_number",
                        columnNames = "job_number"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 30, message = "Job number cannot exceed 30 characters")
    @Column(name = "job_number", length = 30, unique = true)
    private String jobNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "job_date")
    private LocalDate jobDate;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @DecimalMin(
            value = "0.00",
            message = "Discount amount cannot be negative"
    )
    @Column(
            name = "discount_amount",
            precision = 12,
            scale = 2,
            nullable = false
    )
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private JobStatus status = JobStatus.DRAFT;

    @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
    @Column(name = "notes", length = 2000)
    private String notes;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;

        if (this.status == null) {
            this.status = JobStatus.DRAFT;
        }

        if (this.discountAmount == null) {
            this.discountAmount = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
