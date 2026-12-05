package com.vijayalaxmigears.managementsystem.customer.dto;

import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequestDTO {

    public interface Create {}
    public interface Update {}

    @NotNull(
            message = "Customer type is required",
            groups = Create.class
    )
    private CustomerType customerType;

    @NotBlank(
            message = "Customer name is required",
            groups = Create.class
    )
    @Size(max = 150, message = "Name cannot exceed 150 characters")
    private String name;

    @Size(max = 100, message = "Contact person cannot exceed 100 characters")
    private String contactPerson;

    @NotBlank(
            message = "Mobile number is required",
            groups = Create.class
    )
    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Invalid Indian mobile number"
    )
    private String mobileNumber;

    @Pattern(
            regexp = "^$|^[6-9][0-9]{9}$",
            message = "Invalid alternate mobile number"
    )
    private String alternateMobileNumber;

    @Email(message = "Invalid email address")
    @Size(max = 254, message = "Email cannot exceed 254 characters")
    private String email;

    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;

    private String gstNumber;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    /**
     * Conditional validation for customer types.
     */
    @AssertTrue(message = "Invalid customer details. BUSINESS customers require contact person and valid GSTIN. INDIVIDUAL customers cannot have GSTIN.")
    public boolean isCustomerDetailsValid() {

        if (customerType == null) {
            return true;
        }

        if (customerType == CustomerType.BUSINESS) {

            boolean validContactPerson =
                    contactPerson != null &&
                    !contactPerson.isBlank();

            boolean validGst =
                    gstNumber != null &&
                    gstNumber.matches(
                            "(?i)^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$"
                    );

            return validContactPerson && validGst;
        }

        if (customerType == CustomerType.INDIVIDUAL) {

            return gstNumber == null || gstNumber.isBlank();
        }

        return false;
    }
}
