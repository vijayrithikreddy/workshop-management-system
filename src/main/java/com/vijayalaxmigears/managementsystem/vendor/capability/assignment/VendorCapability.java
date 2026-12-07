package com.vijayalaxmigears.managementsystem.vendor.capability.assignment;

import com.vijayalaxmigears.managementsystem.vendor.Vendor;
import com.vijayalaxmigears.managementsystem.vendor.capability.Capability;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "vendor_capabilities",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_vendor_capability",
            columnNames = {"vendor_id", "capability_id"}
        )
    },
    indexes = {
        @Index(name = "idx_vendor_capability_vendor", columnList = "vendor_id"),
        @Index(name = "idx_vendor_capability_capability", columnList = "capability_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorCapability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "capability_id", nullable = false)
    private Capability capability;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {

        this.createdAt = LocalDateTime.now();
    }
}