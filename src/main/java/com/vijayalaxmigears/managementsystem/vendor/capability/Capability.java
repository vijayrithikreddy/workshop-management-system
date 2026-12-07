package com.vijayalaxmigears.managementsystem.vendor.capability;

import com.vijayalaxmigears.managementsystem.vendor.capability.enums.CapabilityStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "capabilities",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_capability_name",
            columnNames = "capability_name"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Capability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Capability name is required")
    @Size(max = 100, message = "Capability name must not exceed 100 characters")
    @Column(name = "capability_name", nullable = false, length = 100)
    private String capabilityName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @NotNull(message = "Capability status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CapabilityStatus status = CapabilityStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Capability(
            Long id,
            String capabilityName,
            String description,
            CapabilityStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.capabilityName = capabilityName;
        this.description = description;
        this.status = status != null ? status : CapabilityStatus.ACTIVE;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        normalizeCapabilityName();

        this.createdAt = now;
        this.updatedAt = now;

        if (this.status == null) {
            this.status = CapabilityStatus.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate() {

        normalizeCapabilityName();
        this.updatedAt = LocalDateTime.now();
    }

    private void normalizeCapabilityName() {

        if (this.capabilityName != null) {
            this.capabilityName = this.capabilityName.trim();
        }
    }
}