
package com.vijayalaxmigears.managementsystem.item.itemspecification;

import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.ItemRepository;
import com.vijayalaxmigears.managementsystem.item.itemspecification.ItemSpecification;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationReorderDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.enums.SpecificationCategory;
import com.vijayalaxmigears.managementsystem.item.exception.ItemNotFoundException;
import com.vijayalaxmigears.managementsystem.item.itemspecification.exception.InvalidItemSpecificationOperationException;
import com.vijayalaxmigears.managementsystem.item.itemspecification.exception.ItemSpecificationNotFoundException;
import com.vijayalaxmigears.managementsystem.job.Job;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ItemSpecificationServiceImpl
        implements ItemSpecificationService {

    private final ItemSpecificationRepository specificationRepository;

    private final ItemRepository itemRepository;

    private final ModelMapper modelMapper;

    // -------------------- Helper Methods --------------------

    private Item findItemOrThrow(Long itemId) {

        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
    }

    private ItemSpecification findSpecificationOrThrow(
            Long itemId,
            Long specificationId
    ) {

        return specificationRepository
                .findByIdAndItemId(specificationId, itemId)
                .orElseThrow(() ->
                        new ItemSpecificationNotFoundException(
                                specificationId,
                                itemId
                        )
                );
    }

    private Job getParentJob(Item item) {

        Job job = item.getJob();

        if (job == null || job.getStatus() == null) {
            throw new InvalidItemSpecificationOperationException(
                    "Item does not have a valid parent Job"
            );
        }

        return job;
    }

    private void validateJobNotCancelled(Item item) {

        Job job = getParentJob(item);

        if (job.getStatus() == JobStatus.CANCELLED) {
            log.warn(
                    "Operation rejected because parent Job is cancelled. Item ID: {}",
                    item.getId()
            );

            throw new InvalidItemSpecificationOperationException(
                    "Specifications belonging to a CANCELLED Job cannot be modified"
            );
        }
    }

    private void validateDeletionAllowed(Item item) {

        Job job = getParentJob(item);

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new InvalidItemSpecificationOperationException(
                    "Specifications can only be deleted while the parent Job is in DRAFT status"
            );
        }
    }

    private ItemSpecificationResponseDTO toResponseDTO(
            ItemSpecification specification
    ) {

        ItemSpecificationResponseDTO response =
                modelMapper.map(
                        specification,
                        ItemSpecificationResponseDTO.class
                );

        response.setItemId(specification.getItem().getId());

        return response;
    }

    private List<ItemSpecificationResponseDTO> toResponseDTOList(
            List<ItemSpecification> specifications
    ) {

        return specifications.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    // -------------------- Add Specification --------------------

    @Override
    @Transactional
    public ItemSpecificationResponseDTO addSpecification(
            Long itemId,
            ItemSpecificationRequestDTO requestDTO
    ) {

        log.info(
                "Adding specification to Item ID: {}",
                itemId
        );

        Item item = findItemOrThrow(itemId);

        validateJobNotCancelled(item);

        ItemSpecification specification =
                modelMapper.map(
                        requestDTO,
                        ItemSpecification.class
                );

        // Associate the existing Item explicitly.
        specification.setItem(item);

        ItemSpecification savedSpecification =
                specificationRepository.save(specification);

        log.info(
                "Specification created successfully. Specification ID: {}, Item ID: {}",
                savedSpecification.getId(),
                itemId
        );

        return toResponseDTO(savedSpecification);
    }

    // -------------------- Retrieve All Specifications --------------------

    @Override
    public List<ItemSpecificationResponseDTO> getSpecifications(
            Long itemId
    ) {

        log.debug(
                "Retrieving specifications for Item ID: {}",
                itemId
        );

        findItemOrThrow(itemId);

        List<ItemSpecification> specifications =
                specificationRepository.findAllByItemIdOrdered(itemId);

        return toResponseDTOList(specifications);
    }

    // -------------------- Retrieve One Specification --------------------

    @Override
    public ItemSpecificationResponseDTO getSpecificationById(
            Long itemId,
            Long specificationId
    ) {

        log.debug(
                "Retrieving specification ID: {} for Item ID: {}",
                specificationId,
                itemId
        );

        findItemOrThrow(itemId);

        ItemSpecification specification =
                findSpecificationOrThrow(itemId, specificationId);

        return toResponseDTO(specification);
    }

    // -------------------- Update Specification --------------------

    @Override
    @Transactional
    public ItemSpecificationResponseDTO updateSpecification(
            Long itemId,
            Long specificationId,
            ItemSpecificationUpdateDTO updateDTO
    ) {

        log.info(
                "Updating specification ID: {} for Item ID: {}",
                specificationId,
                itemId
        );

        Item item = findItemOrThrow(itemId);

        validateJobNotCancelled(item);

        ItemSpecification specification =
                findSpecificationOrThrow(itemId, specificationId);

        // Reject explicitly blank values.
        if (updateDTO.getParameterName() != null
                && updateDTO.getParameterName().isBlank()) {

            throw new InvalidItemSpecificationOperationException(
                    "Parameter name cannot be blank"
            );
        }

        if (updateDTO.getParameterValue() != null
                && updateDTO.getParameterValue().isBlank()) {

            throw new InvalidItemSpecificationOperationException(
                    "Parameter value cannot be blank"
            );
        }

        // Update only supplied fields.
        // Parent Item, ID and createdAt remain unchanged.

        if (updateDTO.getParameterName() != null) {
            specification.setParameterName(
                    updateDTO.getParameterName()
            );
        }

        if (updateDTO.getParameterValue() != null) {
            specification.setParameterValue(
                    updateDTO.getParameterValue()
            );
        }

        if (updateDTO.getUnit() != null) {
            specification.setUnit(updateDTO.getUnit());
        }

        if (updateDTO.getCategory() != null) {
            specification.setCategory(updateDTO.getCategory());
        }

        if (updateDTO.getDisplayOrder() != null) {
            specification.setDisplayOrder(
                    updateDTO.getDisplayOrder()
            );
        }

        ItemSpecification updated =
                specificationRepository.save(specification);

        log.info(
                "Specification updated successfully. ID: {}",
                specificationId
        );

        return toResponseDTO(updated);
    }

    // -------------------- Delete Specification --------------------

    @Override
    @Transactional
    public void deleteSpecification(
            Long itemId,
            Long specificationId
    ) {

        log.info(
                "Deleting specification ID: {} from Item ID: {}",
                specificationId,
                itemId
        );

        Item item = findItemOrThrow(itemId);

        validateDeletionAllowed(item);

        ItemSpecification specification =
                findSpecificationOrThrow(itemId, specificationId);

        specificationRepository.delete(specification);

        log.info(
                "Specification deleted successfully. ID: {}",
                specificationId
        );
    }

    // -------------------- Filter By Category --------------------

    @Override
    public List<ItemSpecificationResponseDTO> getSpecificationsByCategory(
            Long itemId,
            SpecificationCategory category
    ) {

        log.debug(
                "Retrieving category {} specifications for Item ID: {}",
                category,
                itemId
        );

        findItemOrThrow(itemId);

        List<ItemSpecification> specifications =
                specificationRepository
                        .findByItemIdAndCategoryOrderByDisplayOrderAscIdAsc(
                                itemId,
                                category
                        );

        return toResponseDTOList(specifications);
    }

    // -------------------- Reorder Specifications --------------------

    @Override
    @Transactional
    public List<ItemSpecificationResponseDTO> reorderSpecifications(
            Long itemId,
            ItemSpecificationReorderDTO reorderDTO
    ) {

        log.info(
                "Reordering specifications for Item ID: {}",
                itemId
        );

        Item item = findItemOrThrow(itemId);

        validateJobNotCancelled(item);

        List<ItemSpecificationReorderDTO.SpecificationOrderEntry> entries =
                reorderDTO.getSpecifications();

        // Check duplicate specification IDs.
        Set<Long> requestedIds = new HashSet<>();

        for (ItemSpecificationReorderDTO.SpecificationOrderEntry entry
                : entries) {

            if (!requestedIds.add(entry.getSpecificationId())) {
                throw new InvalidItemSpecificationOperationException(
                        "Duplicate specification ID in reorder request: "
                                + entry.getSpecificationId()
                );
            }
        }

        // Retrieve only specifications belonging to this Item.
        List<ItemSpecification> specifications =
                specificationRepository.findByItemIdAndIdIn(
                        itemId,
                        List.copyOf(requestedIds)
                );

        // Reject missing or unrelated specification IDs.
        if (specifications.size() != requestedIds.size()) {

            Set<Long> foundIds = specifications.stream()
                    .map(ItemSpecification::getId)
                    .collect(Collectors.toSet());

            Set<Long> invalidIds = new HashSet<>(requestedIds);
            invalidIds.removeAll(foundIds);

            throw new ItemSpecificationNotFoundException(
                    "Specifications not found under Item ID "
                            + itemId + ": " + invalidIds
            );
        }

        Map<Long, Integer> orderMap = entries.stream()
                .collect(Collectors.toMap(
                        ItemSpecificationReorderDTO.SpecificationOrderEntry
                                ::getSpecificationId,
                        ItemSpecificationReorderDTO.SpecificationOrderEntry
                                ::getDisplayOrder
                ));

        // Modify only displayOrder.
        for (ItemSpecification specification : specifications) {

            specification.setDisplayOrder(
                    orderMap.get(specification.getId())
            );
        }

        specificationRepository.saveAll(specifications);

        log.info(
                "Successfully reordered {} specifications for Item ID: {}",
                specifications.size(),
                itemId
        );

        // Return all specifications in their updated display order.
        return toResponseDTOList(
                specificationRepository.findAllByItemIdOrdered(itemId)
        );
    }
}
