
package com.vijayalaxmigears.managementsystem.item;

import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    // Retrieve Items by Job
    List<Item> findByJobId(Long jobId);

    // Retrieve Items by Job and GearType
    List<Item> findByJobIdAndGearType(Long jobId, GearType gearType);

    // Filter by GearType
    List<Item> findByGearType(GearType gearType);

    // Filter by MaterialType
    List<Item> findByMaterialType(MaterialType materialType);

    // Filter by InspectionStatus
    List<Item> findByInspectionStatus(InspectionStatus inspectionStatus);

    // Filter by Job and InspectionStatus
    List<Item> findByJobIdAndInspectionStatus(
            Long jobId,
            InspectionStatus inspectionStatus
    );

    // Partial, case-insensitive name search
    List<Item> findByItemNameContainingIgnoreCase(String itemName);

    // Check whether Item belongs to a particular Job
    boolean existsByIdAndJobId(Long id, Long jobId);

    // Retrieve Items ordered by creation date
    List<Item> findAllByOrderByCreatedAtDesc();

    // Retrieve Job Items ordered by creation date
    List<Item> findByJobIdOrderByCreatedAtDesc(Long jobId);

    // Count Items belonging to a Job
    long countByJobId(Long jobId);

    // Retrieve Items belonging to multiple Jobs
    List<Item> findByJobIdInOrderByCreatedAtDesc(
            Collection<Long> jobIds
    );
}
