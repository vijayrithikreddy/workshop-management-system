
package com.vijayalaxmigears.managementsystem.customer;

import com.vijayalaxmigears.managementsystem.customer.dto.CustomerRequestDTO;
import com.vijayalaxmigears.managementsystem.customer.dto.CustomerResponseDTO;
import com.vijayalaxmigears.managementsystem.customer.dto.CustomerSummaryDTO;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerStatus;
import com.vijayalaxmigears.managementsystem.customer.enums.CustomerType;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;


    // ==================== CREATE ====================

    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(
            @Valid @RequestBody CustomerRequestDTO requestDTO
    ) {

        CustomerResponseDTO response =
                customerService.createCustomer(requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ==================== READ ====================

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(
            @PathVariable Long id
    ) {

        CustomerResponseDTO response =
                customerService.getCustomerById(id);

        return ResponseEntity.ok(response);
    }


    @GetMapping
    public ResponseEntity<Page<CustomerSummaryDTO>> getAllCustomers(
            @PageableDefault(size = 10, sort = "name") Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.getAllCustomers(pageable);

        return ResponseEntity.ok(response);
    }


    // ==================== SEARCH ====================

    @GetMapping("/search")
    public ResponseEntity<Page<CustomerSummaryDTO>> searchCustomersByName(
            @RequestParam String name,
            @PageableDefault(size = 10, sort = "name") Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.searchCustomersByName(name, pageable);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/mobile/{mobileNumber}")
    public ResponseEntity<Page<CustomerSummaryDTO>> getCustomersByMobileNumber(
            @PathVariable String mobileNumber,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.getCustomersByMobileNumber(
                        mobileNumber,
                        pageable
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/status/{status}")
    public ResponseEntity<Page<CustomerSummaryDTO>> getCustomersByStatus(
            @PathVariable CustomerStatus status,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.getCustomersByStatus(status, pageable);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/type/{customerType}")
    public ResponseEntity<Page<CustomerSummaryDTO>> getCustomersByType(
            @PathVariable CustomerType customerType,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.getCustomersByType(customerType, pageable);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/search/name-status")
    public ResponseEntity<Page<CustomerSummaryDTO>> searchByNameAndStatus(
            @RequestParam String name,
            @RequestParam CustomerStatus status,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.searchCustomersByNameAndStatus(
                        name,
                        status,
                        pageable
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/search/mobile-status")
    public ResponseEntity<Page<CustomerSummaryDTO>> searchByMobileAndStatus(
            @RequestParam String mobileNumber,
            @RequestParam CustomerStatus status,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.searchCustomersByMobileAndStatus(
                        mobileNumber,
                        status,
                        pageable
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/search/name-type")
    public ResponseEntity<Page<CustomerSummaryDTO>> searchByNameAndType(
            @RequestParam String name,
            @RequestParam CustomerType customerType,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.searchCustomersByNameAndType(
                        name,
                        customerType,
                        pageable
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/search/active")
    public ResponseEntity<Page<CustomerSummaryDTO>> searchActiveCustomers(
            @RequestParam String name,
            @PageableDefault(size = 10) Pageable pageable
    ) {

        Page<CustomerSummaryDTO> response =
                customerService.searchActiveCustomersByName(name, pageable);

        return ResponseEntity.ok(response);
    }


    // ==================== UPDATE ====================

    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Validated(CustomerRequestDTO.Update.class)
            @RequestBody CustomerRequestDTO requestDTO
    ) {

        CustomerResponseDTO response =
                customerService.updateCustomer(id, requestDTO);

        return ResponseEntity.ok(response);
    }


    // ==================== STATUS MANAGEMENT ====================

    @PatchMapping("/{id}/activate")
    public ResponseEntity<CustomerResponseDTO> activateCustomer(
            @PathVariable Long id
    ) {

        CustomerResponseDTO response =
                customerService.activateCustomer(id);

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<CustomerResponseDTO> deactivateCustomer(
            @PathVariable Long id
    ) {

        CustomerResponseDTO response =
                customerService.deactivateCustomer(id);

        return ResponseEntity.ok(response);
    }
}
