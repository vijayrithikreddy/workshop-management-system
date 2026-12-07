
package com.vijayalaxmigears.managementsystem.item;

import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;
import com.vijayalaxmigears.managementsystem.job.Job;
import com.vijayalaxmigears.managementsystem.job.JobRepository;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import com.vijayalaxmigears.managementsystem.item.dto.ItemInspectionUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemRequestDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemResponseDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.exception.InvalidItemOperationException;
import com.vijayalaxmigears.managementsystem.item.exception.ItemNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final JobRepository jobRepository;
    private final ModelMapper modelMapper;

    // -------------------- Helper Methods --------------------

    private Job findJobOrThrow(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found with ID: " + jobId
                ));
    }

    private Item findItemOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException(id));
    }

    private ItemResponseDTO convertToResponseDTO(Item item) {
        ItemResponseDTO responseDTO =
                modelMapper.map(item, ItemResponseDTO.class);

        responseDTO.setJobId(item.getJob().getId());

        return responseDTO;
    }

    private List<ItemResponseDTO> convertToResponseDTOList(
            List<Item> items
    ) {
        return items.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    private void verifyJobExists(Long jobId) {
        findJobOrThrow(jobId);
    }

    // -------------------- Create Item --------------------

    @Override
    @Transactional
    public ItemResponseDTO createItem(ItemRequestDTO requestDTO) {

        log.info("Creating Item for Job ID: {}", requestDTO.getJobId());

        Job job = findJobOrThrow(requestDTO.getJobId());

        if (job.getStatus() != JobStatus.DRAFT) {
            log.warn(
                    "Cannot add Item to non-draft Job ID: {}",
                    requestDTO.getJobId()
            );

            throw new InvalidItemOperationException(
                    "Items can only be added to Jobs in DRAFT status"
            );
        }

        Item item = modelMapper.map(requestDTO, Item.class);

        // Associate the existing Job
        item.setJob(job);

        // Inspection status defaults to PENDING
        if (item.getInspectionStatus() == null) {
            item.setInspectionStatus(InspectionStatus.PENDING);
        }

        Item savedItem = itemRepository.save(item);

        log.info(
                "Item created successfully. Item ID: {}, Job ID: {}",
                savedItem.getId(),
                requestDTO.getJobId()
        );

        return convertToResponseDTO(savedItem);
    }

    // -------------------- Retrieve All Items --------------------

    @Override
    public List<ItemResponseDTO> getAllItems() {

        log.debug("Retrieving all Items");

        return convertToResponseDTOList(
                itemRepository.findAllByOrderByCreatedAtDesc()
        );
    }

    // -------------------- Retrieve Item By ID --------------------

    @Override
    public ItemResponseDTO getItemById(Long id) {

        log.debug("Retrieving Item ID: {}", id);

        Item item = findItemOrThrow(id);

        return convertToResponseDTO(item);
    }

    // -------------------- Retrieve Items By Job --------------------

    @Override
    public List<ItemResponseDTO> getItemsByJobId(Long jobId) {

        log.debug("Retrieving Items for Job ID: {}", jobId);

        verifyJobExists(jobId);

        List<Item> items =
                itemRepository.findByJobIdOrderByCreatedAtDesc(jobId);

        return convertToResponseDTOList(items);
    }

    // -------------------- Filter By Gear Type --------------------

    @Override
    public List<ItemResponseDTO> getItemsByGearType(
            GearType gearType
    ) {
        log.debug("Filtering Items by GearType: {}", gearType);

        return convertToResponseDTOList(
                itemRepository.findByGearType(gearType)
        );
    }

    @Override
    public List<ItemResponseDTO> getItemsByJobIdAndGearType(
            Long jobId,
            GearType gearType
    ) {
        verifyJobExists(jobId);

        return convertToResponseDTOList(
                itemRepository.findByJobIdAndGearType(jobId, gearType)
        );
    }

    // -------------------- Filter By Material Type --------------------

    @Override
    public List<ItemResponseDTO> getItemsByMaterialType(
            MaterialType materialType
    ) {
        log.debug("Filtering Items by MaterialType: {}", materialType);

        return convertToResponseDTOList(
                itemRepository.findByMaterialType(materialType)
        );
    }

    // -------------------- Filter By Inspection Status --------------------

    @Override
    public List<ItemResponseDTO> getItemsByInspectionStatus(
            InspectionStatus inspectionStatus
    ) {
        log.debug(
                "Filtering Items by InspectionStatus: {}",
                inspectionStatus
        );

        return convertToResponseDTOList(
                itemRepository.findByInspectionStatus(inspectionStatus)
        );
    }

    @Override
    public List<ItemResponseDTO> getItemsByJobIdAndInspectionStatus(
            Long jobId,
            InspectionStatus inspectionStatus
    ) {
        verifyJobExists(jobId);

        return convertToResponseDTOList(
                itemRepository.findByJobIdAndInspectionStatus(
                        jobId,
                        inspectionStatus
                )
        );
    }

    // -------------------- Retrieve Items By Multiple Jobs --------------------

    @Override
    public List<ItemResponseDTO> getItemsByJobIds(
            Collection<Long> jobIds
    ) {
        if (jobIds == null || jobIds.isEmpty()) {
            return List.of();
        }

        return convertToResponseDTOList(
                itemRepository.findByJobIdInOrderByCreatedAtDesc(jobIds)
        );
    }

    // -------------------- Search Items --------------------

    @Override
    public List<ItemResponseDTO> searchItemsByName(String query) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Item search query cannot be empty"
            );
        }

        String searchQuery = query.trim();

        log.debug("Searching Items by name");

        return convertToResponseDTOList(
                itemRepository.findByItemNameContainingIgnoreCase(
                        searchQuery
                )
        );
    }

    // -------------------- Update Item --------------------

    @Override
    @Transactional
    public ItemResponseDTO updateItem(
            Long id,
            ItemUpdateDTO updateDTO
    ) {

        log.info("Updating Item ID: {}", id);

        Item item = findItemOrThrow(id);

        // Verify that the parent Job still exists
        Job job = findJobOrThrow(item.getJob().getId());

        // Do not change the parent Job relationship
        if (job.getId() == null) {
            throw new InvalidItemOperationException(
                    "Item must belong to a valid Job"
            );
        }

        // Explicit mapping prevents null values from overwriting
        // existing Item properties.

        if (updateDTO.getItemName() != null) {
            item.setItemName(updateDTO.getItemName());
        }

        if (updateDTO.getGearType() != null) {
            item.setGearType(updateDTO.getGearType());
        }

        if (updateDTO.getQuantity() != null) {
            item.setQuantity(updateDTO.getQuantity());
        }

        if (updateDTO.getUnitPrice() != null) {
            item.setUnitPrice(updateDTO.getUnitPrice());
        }

        if (updateDTO.getMaterialType() != null) {
            item.setMaterialType(updateDTO.getMaterialType());
        }

        if (updateDTO.getOtherMaterialDescription() != null) {
            item.setOtherMaterialDescription(
                    updateDTO.getOtherMaterialDescription()
            );
        }

        Item updatedItem = itemRepository.save(item);

        log.info("Item updated successfully. Item ID: {}", id);

        return convertToResponseDTO(updatedItem);
    }

    // -------------------- Update Inspection --------------------

    @Override
    @Transactional
    public ItemResponseDTO updateItemInspection(
            Long id,
            ItemInspectionUpdateDTO inspectionDTO
    ) {

        log.info("Updating inspection for Item ID: {}", id);

        Item item = findItemOrThrow(id);

        // Only inspection-related fields are modified.
        item.setInspectionStatus(inspectionDTO.getInspectionStatus());

        if (inspectionDTO.getInspectionDate() != null) {
            item.setInspectionDate(inspectionDTO.getInspectionDate());
        }

        if (inspectionDTO.getInspectedBy() != null) {
            item.setInspectedBy(inspectionDTO.getInspectedBy());
        }

        if (inspectionDTO.getInspectionRemarks() != null) {
            item.setInspectionRemarks(
                    inspectionDTO.getInspectionRemarks()
            );
        }

        Item updatedItem = itemRepository.save(item);

        log.info(
                "Inspection updated successfully for Item ID: {}",
                id
        );

        return convertToResponseDTO(updatedItem);
    }

    // -------------------- Remove Item --------------------

    @Override
    @Transactional
    public void removeItem(Long id) {

        log.info("Removing Item ID: {}", id);

        Item item = findItemOrThrow(id);

        Job job = findJobOrThrow(item.getJob().getId());

        if (job.getStatus() != JobStatus.DRAFT) {

            log.warn(
                    "Item removal rejected. Item ID: {}, Job ID: {}",
                    id,
                    job.getId()
            );

            throw new InvalidItemOperationException(
                    "Items belonging to registered Jobs cannot be removed"
            );
        }

        itemRepository.delete(item);

        log.info("Item removed successfully. Item ID: {}", id);
    }

    // -------------------- Item Count --------------------

    @Override
    public long getItemCountByJobId(Long jobId) {

        log.debug("Counting Items for Job ID: {}", jobId);

        verifyJobExists(jobId);

        return itemRepository.countByJobId(jobId);
    }
}
