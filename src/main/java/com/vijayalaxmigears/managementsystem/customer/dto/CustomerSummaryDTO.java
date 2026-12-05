package com.vijayalaxmigears.managementsystem.customer.dto;

import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSummaryDTO {

    private Long id;

    private String name;

    private CustomerType customerType;

    private String mobileNumber;

    private CustomerStatus status;

    private LocalDate lastJobDate;
}
