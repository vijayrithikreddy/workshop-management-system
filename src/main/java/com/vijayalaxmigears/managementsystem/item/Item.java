
package com.vijayalaxmigears.managementsystem.item;

import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;
import com.vijayalaxmigears.managementsystem.job.Job;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many Items belong to one Job
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Size(max = 150)
    @Column(name = "item_name", length = 150)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @Column(name = "gear_type")
    private GearType gearType;

    @Min(value = 1, message = "Quantity must be greater than zero")
    @Column(name = "quantity")
    private Integer quantity;

    @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
    @Column(name = "unit_price", precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_type")
    private MaterialType materialType;

    @Size(max = 150)
    @Column(name = "other_material_description", length = 150)
    private String otherMaterialDescription;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(
        name = "inspection_status",
        nullable = false,
        length = 20
    )
    private InspectionStatus inspectionStatus = InspectionStatus.PENDING;

    @Column(name = "inspection_date")
    private LocalDate inspectionDate;

    @Size(max = 100)
    @Column(name = "inspected_by", length = 100)
    private String inspectedBy;

    @Size(max = 1000)
    @Column(name = "inspection_remarks", length = 1000)
    private String inspectionRemarks;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Automatically initialize timestamps and default values
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;

        if (this.inspectionStatus == null) {
            this.inspectionStatus = InspectionStatus.PENDING;
        }
    }

    // Automatically update updatedAt
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
