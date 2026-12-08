package com.vijayalaxmigears.managementsystem.item.itemprocess;

import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ExecutionType;
import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ItemProcessStatus;
import com.vijayalaxmigears.managementsystem.process.Process;
import com.vijayalaxmigears.managementsystem.vendor.Vendor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "item_processes",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_item_process_item_process",
                        columnNames = {"item_id", "process_id"}
                )
        }
)
@Check(
        constraints = """
                (planned_sequence IS NULL OR planned_sequence > 0)
                AND
                (actual_sequence IS NULL OR actual_sequence > 0)
                """
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Item to which this process belongs
    @NotNull(message = "Item is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    // Process selected from the Process master table
    @NotNull(message = "Process is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_id", nullable = false)
    private Process process;

    // Order in which the process was initially planned
    @Positive(message = "Planned sequence must be positive")
    @Column(name = "planned_sequence")
    private Integer plannedSequence;

    // Indicates whether the process has entered actual production flow
    @NotNull(message = "Added to flow status is required")
    @Column(name = "added_to_flow", nullable = false)
    @Builder.Default
    private Boolean addedToFlow = false;

    // Actual production sequence
    @Positive(message = "Actual sequence must be positive")
    @Column(name = "actual_sequence")
    private Integer actualSequence;

    // Whether the process is performed internally or externally
    @Enumerated(EnumType.STRING)
    @Column(name = "execution_type", length = 20)
    private ExecutionType executionType;

    // Vendor assigned when execution type is OUTSIDE
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;

    // Production status of this particular process
    @NotNull(message = "Item process status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private ItemProcessStatus status = ItemProcessStatus.NOT_STARTED;

    // Time when production started
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    // Time when production completed
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (addedToFlow == null) {
            addedToFlow = false;
        }

        if (status == null) {
            status = ItemProcessStatus.NOT_STARTED;
        }
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = LocalDateTime.now();
    }
}