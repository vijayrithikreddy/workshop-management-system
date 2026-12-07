package com.vijayalaxmigears.managementsystem.vendor;

import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "vendors")
@Getter
@Setter
@NoArgsConstructor
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Shop name is required")
    @Size(max = 150, message = "Shop name must not exceed 150 characters")
    @Column(name = "shop_name", nullable = false, length = 150)
    private String shopName;

    @Size(max = 100, message = "Contact name must not exceed 100 characters")
    @Column(name = "contact_name", length = 100)
    private String contactName;

    @NotBlank(message = "Contact number is required")
    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Contact number must be a valid 10-digit Indian mobile number"
    )
    @Column(name = "contact_number", nullable = false, length = 10)
    private String contactNumber;

    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Alternate number must be a valid 10-digit Indian mobile number",
            flags = Pattern.Flag.UNICODE_CASE
    )
    @Column(name = "alternate_number", length = 10)
    private String alternateNumber;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    @Column(name = "address", length = 500)
    private String address;

    @NotNull(message = "Vendor status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private VendorStatus status = VendorStatus.ACTIVE;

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

        this.createdAt = now;
        this.updatedAt = now;

        if (this.status == null) {
            this.status = VendorStatus.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}