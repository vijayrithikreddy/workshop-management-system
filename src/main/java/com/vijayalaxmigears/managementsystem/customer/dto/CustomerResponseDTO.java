package com.vijayalaxmigears.managementsystem.customer.dto;

import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponseDTO {

    private Long id;

    private CustomerType customerType;

    private String name;

    private String contactPerson;

    private String mobileNumber;

    private String alternateMobileNumber;

    private String email;

    private String address;

    private String gstNumber;

    private CustomerStatus status;

    private LocalDate lastJobDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
