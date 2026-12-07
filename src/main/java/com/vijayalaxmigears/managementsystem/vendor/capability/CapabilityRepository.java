package com.vijayalaxmigears.managementsystem.vendor.capability;

import com.vijayalaxmigears.managementsystem.vendor.capability.enums.CapabilityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CapabilityRepository
        extends JpaRepository<Capability, Long> {

    Optional<Capability> findByCapabilityNameIgnoreCase(
            String capabilityName
    );

    boolean existsByCapabilityNameIgnoreCase(
            String capabilityName
    );

    boolean existsByCapabilityNameIgnoreCaseAndIdNot(
            String capabilityName,
            Long id
    );

    List<Capability> findByStatus(CapabilityStatus status);

    List<Capability> findByCapabilityNameContainingIgnoreCase(
            String capabilityName
    );

    List<Capability> findByStatusOrderByCapabilityNameAsc(
            CapabilityStatus status
    );
}