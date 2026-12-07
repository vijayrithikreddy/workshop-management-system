package com.vijayalaxmigears.managementsystem.vendor.capability.assignment;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorCapabilityRepository
        extends JpaRepository<VendorCapability, Long> {

    @EntityGraph(attributePaths = {"vendor", "capability"})
    List<VendorCapability> findAllByVendor_Id(Long vendorId);

    @EntityGraph(attributePaths = {"vendor", "capability"})
    List<VendorCapability> findAllByCapability_Id(Long capabilityId);

    boolean existsByVendor_IdAndCapability_Id(
            Long vendorId,
            Long capabilityId
    );

    @EntityGraph(attributePaths = {"vendor", "capability"})
    Optional<VendorCapability> findByVendor_IdAndCapability_Id(
            Long vendorId,
            Long capabilityId
    );

    long deleteByVendor_IdAndCapability_Id(
            Long vendorId,
            Long capabilityId
    );

    boolean existsByCapability_Id(Long capabilityId);
}