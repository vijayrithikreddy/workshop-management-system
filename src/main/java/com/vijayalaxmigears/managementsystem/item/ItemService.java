
package com.vijayalaxmigears.managementsystem.item;

import com.vijayalaxmigears.managementsystem.item.dto.ItemInspectionUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemRequestDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemResponseDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;

import java.util.Collection;
import java.util.List;

public interface ItemService {

    // Create
    ItemResponseDTO createItem(ItemRequestDTO requestDTO);

    // Retrieve
    List<ItemResponseDTO> getAllItems();

    ItemResponseDTO getItemById(Long id);

    List<ItemResponseDTO> getItemsByJobId(Long jobId);

    List<ItemResponseDTO> getItemsByGearType(GearType gearType);

    List<ItemResponseDTO> getItemsByMaterialType(MaterialType materialType);

    List<ItemResponseDTO> getItemsByInspectionStatus(
            InspectionStatus inspectionStatus
    );

    List<ItemResponseDTO> getItemsByJobIdAndInspectionStatus(
            Long jobId,
            InspectionStatus inspectionStatus
    );

    List<ItemResponseDTO> getItemsByJobIdAndGearType(
            Long jobId,
            GearType gearType
    );

    List<ItemResponseDTO> getItemsByJobIds(Collection<Long> jobIds);

    List<ItemResponseDTO> searchItemsByName(String query);

    // Update
    ItemResponseDTO updateItem(Long id, ItemUpdateDTO updateDTO);

    ItemResponseDTO updateItemInspection(
            Long id,
            ItemInspectionUpdateDTO inspectionDTO
    );

    // Delete
    void removeItem(Long id);

    // Additional operations
    long getItemCountByJobId(Long jobId);
}
