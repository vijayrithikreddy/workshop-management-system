
package com.vijayalaxmigears.managementsystem.customer;

import com.vijayalaxmigears.managementsystem.customer.dto.CustomerRequestDTO;
import com.vijayalaxmigears.managementsystem.customer.dto.CustomerResponseDTO;
import com.vijayalaxmigears.managementsystem.customer.dto.CustomerSummaryDTO;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    // CREATE
    CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO);


    // READ
    CustomerResponseDTO getCustomerById(Long id);

    Page<CustomerSummaryDTO> getAllCustomers(Pageable pageable);

    Page<CustomerSummaryDTO> searchCustomersByName(
            String name,
            Pageable pageable
    );

    Page<CustomerSummaryDTO> getCustomersByMobileNumber(
            String mobileNumber,
            Pageable pageable
    );

    Page<CustomerSummaryDTO> getCustomersByStatus(
            CustomerStatus status,
            Pageable pageable
    );

    Page<CustomerSummaryDTO> getCustomersByType(
            CustomerType customerType,
            Pageable pageable
    );

    Page<CustomerSummaryDTO> searchCustomersByNameAndStatus(
            String name,
            CustomerStatus status,
            Pageable pageable
    );

    Page<CustomerSummaryDTO> searchCustomersByMobileAndStatus(
            String mobileNumber,
            CustomerStatus status,
            Pageable pageable
    );

    Page<CustomerSummaryDTO> searchCustomersByNameAndType(
            String name,
            CustomerType customerType,
            Pageable pageable
    );

    Page<CustomerSummaryDTO> searchActiveCustomersByName(
            String name,
            Pageable pageable
    );


    // UPDATE
    CustomerResponseDTO updateCustomer(
            Long id,
            CustomerRequestDTO requestDTO
    );


    // STATUS MANAGEMENT
    CustomerResponseDTO activateCustomer(Long id);

    CustomerResponseDTO deactivateCustomer(Long id);
}
