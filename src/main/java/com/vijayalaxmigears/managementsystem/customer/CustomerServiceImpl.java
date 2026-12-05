
package com.vijayalaxmigears.managementsystem.customer;

import com.vijayalaxmigears.managementsystem.customer.dto.CustomerRequestDTO;
import com.vijayalaxmigears.managementsystem.customer.dto.CustomerResponseDTO;
import com.vijayalaxmigears.managementsystem.customer.dto.CustomerSummaryDTO;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import com.vijayalaxmigears.managementsystem.customer.exception.CustomerNotFoundException;
import com.vijayalaxmigears.managementsystem.customer.exception.CustomerValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.modelmapper.ModelMapper;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;


    // ==================== CREATE ====================

    @Override
    @Transactional
    public CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO) {

        log.info("Customer creation request received");

        try {
            Customer customer = modelMapper.map(
                    requestDTO,
                    Customer.class
            );

            normalizeGstNumber(customer);

            log.debug("Customer DTO mapped to entity");

            validateCustomerDetails(customer);

            log.info("Customer validation completed");

            Customer savedCustomer = customerRepository.save(customer);

            log.info(
                    "Customer created successfully. Customer ID: {}",
                    savedCustomer.getId()
            );

            return modelMapper.map(
                    savedCustomer,
                    CustomerResponseDTO.class
            );

        } catch (CustomerValidationException |
                 DataIntegrityViolationException exception) {

            log.warn("Customer creation failed: {}", exception.getMessage());

            throw exception;
        }
    }


    // ==================== READ ====================

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {

        log.info("Retrieving customer. ID: {}", id);

        Customer customer = findCustomerById(id);

        return modelMapper.map(
                customer,
                CustomerResponseDTO.class
        );
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> getAllCustomers(Pageable pageable) {

        log.info("Retrieving all customers with pagination");

        Page<Customer> customers =
                customerRepository.findAll(pageable);

        log.info(
                "Customer results returned: {}",
                customers.getNumberOfElements()
        );

        return customers.map(
                customer -> modelMapper.map(
                        customer,
                        CustomerSummaryDTO.class
                )
        );
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> searchCustomersByName(
            String name,
            Pageable pageable
    ) {

        log.info("Searching customers by name");

        Page<Customer> customers =
                customerRepository.findByNameContainingIgnoreCase(
                        name,
                        pageable
                );

        return toSummaryPage(customers);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> getCustomersByMobileNumber(
            String mobileNumber,
            Pageable pageable
    ) {

        log.info("Searching customers by mobile number");

        Page<Customer> customers =
                customerRepository.findByMobileNumber(
                        mobileNumber,
                        pageable
                );

        return toSummaryPage(customers);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> getCustomersByStatus(
            CustomerStatus status,
            Pageable pageable
    ) {

        log.info("Filtering customers by status: {}", status);

        Page<Customer> customers =
                customerRepository.findByStatus(
                        status,
                        pageable
                );

        return toSummaryPage(customers);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> getCustomersByType(
            CustomerType customerType,
            Pageable pageable
    ) {

        log.info("Filtering customers by type: {}", customerType);

        Page<Customer> customers =
                customerRepository.findByCustomerType(
                        customerType,
                        pageable
                );

        return toSummaryPage(customers);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> searchCustomersByNameAndStatus(
            String name,
            CustomerStatus status,
            Pageable pageable
    ) {

        log.info("Searching customers by name and status");

        Page<Customer> customers =
                customerRepository.findByNameContainingIgnoreCaseAndStatus(
                        name,
                        status,
                        pageable
                );

        return toSummaryPage(customers);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> searchCustomersByMobileAndStatus(
            String mobileNumber,
            CustomerStatus status,
            Pageable pageable
    ) {

        log.info("Searching customers by mobile number and status");

        Page<Customer> customers =
                customerRepository.findByMobileNumberAndStatus(
                        mobileNumber,
                        status,
                        pageable
                );

        return toSummaryPage(customers);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> searchCustomersByNameAndType(
            String name,
            CustomerType customerType,
            Pageable pageable
    ) {

        log.info("Searching customers by name and customer type");

        Page<Customer> customers =
                customerRepository.findByNameContainingIgnoreCaseAndCustomerType(
                        name,
                        customerType,
                        pageable
                );

        return toSummaryPage(customers);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CustomerSummaryDTO> searchActiveCustomersByName(
            String name,
            Pageable pageable
    ) {

        log.info("Searching active customers by name");

        Page<Customer> customers =
                customerRepository.findByStatusAndNameContainingIgnoreCase(
                        CustomerStatus.ACTIVE,
                        name,
                        pageable
                );

        return toSummaryPage(customers);
    }


    // ==================== UPDATE ====================

    @Override
    @Transactional
    public CustomerResponseDTO updateCustomer(
            Long id,
            CustomerRequestDTO requestDTO
    ) {

        log.info("Updating customer. ID: {}", id);

        Customer existingCustomer = findCustomerById(id);

        CustomerType previousType = existingCustomer.getCustomerType();

        // Preserve existing values when request fields are null.
        // ModelMapper is configured to skip null properties.

        modelMapper.map(requestDTO, existingCustomer);

        // Switching to INDIVIDUAL requires clearing the old GST number.
        if (requestDTO.getCustomerType() == CustomerType.INDIVIDUAL
                && previousType != CustomerType.INDIVIDUAL) {

            existingCustomer.setGstNumber(null);
        }

        normalizeGstNumber(existingCustomer);

        validateCustomerDetails(existingCustomer);

        Customer updatedCustomer =
                customerRepository.save(existingCustomer);

        log.info(
                "Customer updated successfully. ID: {}",
                updatedCustomer.getId()
        );

        return modelMapper.map(
                updatedCustomer,
                CustomerResponseDTO.class
        );
    }


    // ==================== STATUS MANAGEMENT ====================

    @Override
    @Transactional
    public CustomerResponseDTO activateCustomer(Long id) {

        log.info("Customer activation requested. ID: {}", id);

        Customer customer = findCustomerById(id);

        customer.setStatus(CustomerStatus.ACTIVE);

        Customer updatedCustomer =
                customerRepository.save(customer);

        log.info("Customer activated successfully. ID: {}", id);

        return modelMapper.map(
                updatedCustomer,
                CustomerResponseDTO.class
        );
    }


    @Override
    @Transactional
    public CustomerResponseDTO deactivateCustomer(Long id) {

        log.info("Customer deactivation requested. ID: {}", id);

        Customer customer = findCustomerById(id);

        customer.setStatus(CustomerStatus.INACTIVE);

        Customer updatedCustomer =
                customerRepository.save(customer);

        log.info("Customer deactivated successfully. ID: {}", id);

        return modelMapper.map(
                updatedCustomer,
                CustomerResponseDTO.class
        );
    }


    // ==================== PRIVATE HELPERS ====================

    private Customer findCustomerById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() -> {

                    log.warn("Customer not found. ID: {}", id);

                    return new CustomerNotFoundException(
                            "Customer not found with ID: " + id
                    );
                });
    }


    private Page<CustomerSummaryDTO> toSummaryPage(
            Page<Customer> customers
    ) {

        log.debug(
                "Mapping {} customer records to summary DTOs",
                customers.getNumberOfElements()
        );

        return customers.map(
                customer -> modelMapper.map(
                        customer,
                        CustomerSummaryDTO.class
                )
        );
    }


    private void normalizeGstNumber(Customer customer) {

        if (customer.getGstNumber() != null
                && !customer.getGstNumber().isBlank()) {

            customer.setGstNumber(
                    customer.getGstNumber()
                            .trim()
                            .toUpperCase(Locale.ROOT)
            );
        }
    }


    private void validateCustomerDetails(Customer customer) {

        if (!customer.isCustomerDetailsValid()) {

            throw new CustomerValidationException(
                    "Invalid customer details for customer type: "
                            + customer.getCustomerType()
            );
        }
    }
}
