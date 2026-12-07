package com.vijayalaxmigears.managementsystem.item.itemspecification;

import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.itemspecification.enums.SpecificationCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "item_specifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemSpecification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Multiple specifications can belong to one Item
    @NotNull(message = "Item is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @NotBlank(message = "Parameter name is required")
    @Size(max = 100, message = "Parameter name cannot exceed 100 characters")
    @Column(name = "parameter_name", nullable = false, length = 100)
    private String parameterName;

    @NotBlank(message = "Parameter value is required")
    @Size(max = 255, message = "Parameter value cannot exceed 255 characters")
    @Column(name = "parameter_value", nullable = false, length = 255)
    private String parameterValue;

    @Size(max = 30, message = "Unit cannot exceed 30 characters")
    @Column(name = "unit", length = 30)
    private String unit;

    @NotNull(message = "Specification category is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private SpecificationCategory category;

    @Min(value = 0, message = "Display order cannot be negative")
    @Column(name = "display_order")
    private Integer displayOrder;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Initialize timestamps before inserting a record
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    // Update modification timestamp
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
