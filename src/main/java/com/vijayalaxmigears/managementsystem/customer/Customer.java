
package com.vijayalaxmigears.managementsystem.customer;

import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    private static final String INDIAN_MOBILE_REGEX = "^[6-9][0-9]{9}$";

    private static final String GSTIN_REGEX =
            "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Customer type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false, length = 20)
    private CustomerType customerType;

    @NotBlank(message = "Customer name is required")
    @Size(max = 150, message = "Customer name cannot exceed 150 characters")
    @Column(nullable = false, length = 150)
    private String name;

    @Size(max = 100, message = "Contact person cannot exceed 100 characters")
    @Column(name = "contact_person", length = 100)
    private String contactPerson;

    @NotBlank(message = "Mobile number is required")
    @Pattern(
            regexp = INDIAN_MOBILE_REGEX,
            message = "Mobile number must be a valid 10-digit Indian mobile number"
    )
    @Column(name = "mobile_number", nullable = false, length = 10)
    private String mobileNumber;

    @Pattern(
            regexp = INDIAN_MOBILE_REGEX,
            message = "Alternate mobile number must be a valid 10-digit Indian mobile number"
    )
    @Column(name = "alternate_mobile_number", length = 10)
    private String alternateMobileNumber;

    @Email(message = "Please provide a valid email address")
    @Size(max = 254, message = "Email cannot exceed 254 characters")
    @Column(length = 254)
    private String email;

    @Size(max = 500, message = "Address cannot exceed 500 characters")
    @Column(length = 500)
    private String address;

    @Column(name = "gst_number", length = 15)
    private String gstNumber;

    @NotNull(message = "Customer status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CustomerStatus status = CustomerStatus.ACTIVE;

    @Column(name = "last_job_date")
    private LocalDate lastJobDate;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    @Column(length = 1000)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;


    /**
     * Conditional validation for BUSINESS and INDIVIDUAL customers.
     *
     * BUSINESS:
     * - Contact person is mandatory.
     * - GST number is mandatory.
     * - GST number must follow the Indian GSTIN format.
     *
     * INDIVIDUAL:
     * - Contact person is optional.
     * - GST number must be empty.
     */
    @AssertTrue(message = "Invalid customer details: BUSINESS customers require a valid contact person and GSTIN; INDIVIDUAL customers must not have a GSTIN")
    public boolean isCustomerDetailsValid() {

        if (customerType == null) {
            return true;
        }

        if (customerType == CustomerType.BUSINESS) {

            boolean validContactPerson =
                    contactPerson != null && !contactPerson.isBlank();

            boolean validGstNumber =
                    gstNumber != null
                            && gstNumber.matches(
                            "(?i)" + GSTIN_REGEX
                    );

            return validContactPerson && validGstNumber;
        }

        if (customerType == CustomerType.INDIVIDUAL) {

            return gstNumber == null || gstNumber.isBlank();
        }

        return false;
    }


    /**
     * Automatically initializes timestamps before inserting a record.
     */
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;

        normalizeGstNumber();
    }


    /**
     * Automatically updates updatedAt before updating a record.
     */
    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = LocalDateTime.now();

        normalizeGstNumber();
    }


    /**
     * Stores GST numbers in uppercase.
     */
    private void normalizeGstNumber() {

        if (gstNumber != null && !gstNumber.isBlank()) {
            gstNumber = gstNumber.trim().toUpperCase(Locale.ROOT);
        }
    }
}
