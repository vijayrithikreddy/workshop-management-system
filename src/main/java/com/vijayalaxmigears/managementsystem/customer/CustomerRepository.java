
package com.vijayalaxmigears.managementsystem.customer;

import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Exact name search, ignoring case
    List<Customer> findByNameIgnoreCase(String name);

    // Partial name search
    Page<Customer> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    // Exact mobile number search
    List<Customer> findByMobileNumber(String mobileNumber);

    // Paginated exact mobile number search
    Page<Customer> findByMobileNumber(
            String mobileNumber,
            Pageable pageable
    );

    // Filter by status
    Page<Customer> findByStatus(
            CustomerStatus status,
            Pageable pageable
    );

    // Filter by customer type
    Page<Customer> findByCustomerType(
            CustomerType customerType,
            Pageable pageable
    );

    // Search by name and status
    Page<Customer> findByNameContainingIgnoreCaseAndStatus(
            String name,
            CustomerStatus status,
            Pageable pageable
    );

    // Search by mobile number and status
    Page<Customer> findByMobileNumberAndStatus(
            String mobileNumber,
            CustomerStatus status,
            Pageable pageable
    );

    // Search by partial name and customer type
    Page<Customer> findByNameContainingIgnoreCaseAndCustomerType(
            String name,
            CustomerType customerType,
            Pageable pageable
    );

    // Search active customers by name
    Page<Customer> findByStatusAndNameContainingIgnoreCase(
            CustomerStatus status,
            String name,
            Pageable pageable
    );
}
