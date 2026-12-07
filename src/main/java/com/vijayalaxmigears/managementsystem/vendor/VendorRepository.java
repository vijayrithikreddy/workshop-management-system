package com.vijayalaxmigears.managementsystem.vendor;

import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {

    // Case-insensitive partial shop name and contact number search
    List<Vendor> findByShopNameContainingIgnoreCaseOrContactNumberContaining(
            String shopName,
            String contactNumber
    );

    // Filter vendors by status
    List<Vendor> findByStatus(VendorStatus status);
}