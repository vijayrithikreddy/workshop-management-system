
package com.vijayalaxmigears.managementsystem.item.itemspecification;

import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationReorderDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.enums.SpecificationCategory;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationResponseDTO;

import java.util.List;

public interface ItemSpecificationService {

    ItemSpecificationResponseDTO addSpecification(
            Long itemId,
            ItemSpecificationRequestDTO requestDTO
    );

    List<ItemSpecificationResponseDTO> getSpecifications(
            Long itemId
    );

    ItemSpecificationResponseDTO getSpecificationById(
            Long itemId,
            Long specificationId
    );

    ItemSpecificationResponseDTO updateSpecification(
            Long itemId,
            Long specificationId,
            ItemSpecificationUpdateDTO updateDTO
    );

    void deleteSpecification(
            Long itemId,
            Long specificationId
    );

    List<ItemSpecificationResponseDTO> getSpecificationsByCategory(
            Long itemId,
            SpecificationCategory category
    );

    List<ItemSpecificationResponseDTO> reorderSpecifications(
            Long itemId,
            ItemSpecificationReorderDTO reorderDTO
    );
}
