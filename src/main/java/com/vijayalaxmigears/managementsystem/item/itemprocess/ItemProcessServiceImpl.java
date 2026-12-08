package com.vijayalaxmigears.managementsystem.item.itemprocess;

import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.ItemRepository;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.AddProcessToFlowRequestDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessRequestDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessResponseDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.UpdateItemProcessRequestDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ExecutionType;
import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ItemProcessStatus;
import com.vijayalaxmigears.managementsystem.item.itemprocess.exception.DuplicateItemProcessException;
import com.vijayalaxmigears.managementsystem.item.itemprocess.exception.InvalidItemProcessOperationException;
import com.vijayalaxmigears.managementsystem.item.itemprocess.exception.ItemProcessNotFoundException;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import com.vijayalaxmigears.managementsystem.process.Process;
import com.vijayalaxmigears.managementsystem.process.ProcessRepository;
import com.vijayalaxmigears.managementsystem.process.enums.ProcessStatus;
import com.vijayalaxmigears.managementsystem.vendor.Vendor;
import com.vijayalaxmigears.managementsystem.vendor.VendorRepository;
import com.vijayalaxmigears.managementsystem.vendor.enums.VendorStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemProcessServiceImpl implements ItemProcessService {

    private final ItemProcessRepository itemProcessRepository;
    private final ItemRepository itemRepository;
    private final ProcessRepository processRepository;
    private final VendorRepository vendorRepository;
    private final ModelMapper modelMapper;
    private final EntityManager entityManager;

    // -------------------------------------------------------------------------
    // Planned process management
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public ItemProcessResponseDto addPlannedProcess(
            Long itemId,
            ItemProcessRequestDto requestDto) {

        Item item = lockItem(itemId);
        Process process = findActiveProcess(requestDto.getProcessId());

        if (itemProcessRepository.existsByItem_IdAndProcess_Id(itemId, process.getId())) {
            throw new DuplicateItemProcessException(
                    "This process is already assigned to the Item."
            );
        }

        List<ItemProcess> plannedProcesses =
                itemProcessRepository
                        .findAllByItem_IdAndAddedToFlowFalseOrderByPlannedSequenceAscIdAsc(itemId);

        int requestedSequence = requestDto.getPlannedSequence() == null
                ? plannedProcesses.size() + 1
                : requestDto.getPlannedSequence();

        if (requestedSequence > plannedProcesses.size() + 1) {
            throw new InvalidItemProcessOperationException(
                    "Planned sequence cannot be greater than the next available position."
            );
        }

        // Shift existing planned processes to make room at the requested position.
        for (ItemProcess plannedProcess : plannedProcesses) {
            if (plannedProcess.getPlannedSequence() >= requestedSequence) {
                plannedProcess.setPlannedSequence(
                        plannedProcess.getPlannedSequence() + 1
                );
            }
        }

        ItemProcess itemProcess = ItemProcess.builder()
                .item(item)
                .process(process)
                .plannedSequence(requestedSequence)
                .addedToFlow(false)
                .actualSequence(null)
                .executionType(null)
                .vendor(null)
                .status(ItemProcessStatus.NOT_STARTED)
                .notes(normalizeNotes(requestDto.getNotes()))
                .build();

        ItemProcess saved = itemProcessRepository.save(itemProcess);

        log.info(
                "Added planned process {} to Item {} at sequence {}",
                process.getName(),
                itemId,
                requestedSequence
        );

        return toResponseDto(saved);
    }

    @Override
    @Transactional
    public List<ItemProcessResponseDto> addPlannedProcesses(
            Long itemId,
            List<Long> processIds) {

        Item item = lockItem(itemId);
        validateProcessIds(processIds);

        if (new HashSet<>(processIds).size() != processIds.size()) {
            throw new DuplicateItemProcessException(
                    "The request contains duplicate Process IDs."
            );
        }

        List<Process> processes = processRepository.findAllById(processIds);

        Map<Long, Process> processMap = processes.stream()
                .collect(Collectors.toMap(Process::getId, Function.identity()));

        if (processMap.size() != processIds.size()) {
            throw new InvalidItemProcessOperationException(
                    "One or more Process IDs do not exist."
            );
        }

        // Validate every process before saving anything.
        for (Long processId : processIds) {
            Process process = processMap.get(processId);

            if (process.getStatus() != ProcessStatus.ACTIVE) {
                throw new InvalidItemProcessOperationException(
                        "Inactive process cannot be assigned: " + process.getName()
                );
            }

            if (itemProcessRepository.existsByItem_IdAndProcess_Id(itemId, processId)) {
                throw new DuplicateItemProcessException(
                        "Process '" + process.getName()
                                + "' is already assigned to this Item."
                );
            }
        }

        Integer maxSequence =
                itemProcessRepository.findMaxPlannedSequenceByItemId(itemId);

        int nextSequence = maxSequence == null ? 1 : maxSequence + 1;

        List<ItemProcess> entities = new ArrayList<>();

        for (Long processId : processIds) {
            ItemProcess itemProcess = ItemProcess.builder()
                    .item(item)
                    .process(processMap.get(processId))
                    .plannedSequence(nextSequence++)
                    .addedToFlow(false)
                    .actualSequence(null)
                    .executionType(null)
                    .vendor(null)
                    .status(ItemProcessStatus.NOT_STARTED)
                    .build();

            entities.add(itemProcess);
        }

        List<ItemProcess> savedProcesses = itemProcessRepository.saveAll(entities);

        log.info(
                "Added {} planned processes to Item {}",
                savedProcesses.size(),
                itemId
        );

        return savedProcesses.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public List<ItemProcessResponseDto> getPlannedProcesses(Long itemId) {

        ensureItemExists(itemId);

        return itemProcessRepository
                .findAllByItem_IdAndAddedToFlowFalseOrderByPlannedSequenceAscIdAsc(itemId)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public List<ItemProcessResponseDto> reorderPlannedProcesses(
            Long itemId,
            List<Long> itemProcessIds) {

        lockItem(itemId);
        validateProcessIds(itemProcessIds);

        if (new HashSet<>(itemProcessIds).size() != itemProcessIds.size()) {
            throw new InvalidItemProcessOperationException(
                    "The reorder request contains duplicate ItemProcess IDs."
            );
        }

        List<ItemProcess> plannedProcesses =
                itemProcessRepository
                        .findAllByItem_IdAndAddedToFlowFalseOrderByPlannedSequenceAscIdAsc(itemId);

        Set<Long> existingIds = plannedProcesses.stream()
                .map(ItemProcess::getId)
                .collect(Collectors.toSet());

        Set<Long> requestedIds = new HashSet<>(itemProcessIds);

        if (!existingIds.equals(requestedIds)) {
            throw new InvalidItemProcessOperationException(
                    "Reordering must include every planned process belonging to this Item, "
                            + "and must not include processes already in the production flow."
            );
        }

        Map<Long, ItemProcess> processMap = plannedProcesses.stream()
                .collect(Collectors.toMap(ItemProcess::getId, Function.identity()));

        List<ItemProcess> reorderedProcesses = new ArrayList<>();

        for (int index = 0; index < itemProcessIds.size(); index++) {
            ItemProcess itemProcess = processMap.get(itemProcessIds.get(index));
            itemProcess.setPlannedSequence(index + 1);
            reorderedProcesses.add(itemProcess);
        }

        List<ItemProcess> saved = itemProcessRepository.saveAll(reorderedProcesses);

        log.info("Reordered {} planned processes for Item {}", saved.size(), itemId);

        return saved.stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public void removePlannedProcess(Long itemId, Long itemProcessId) {

        lockItem(itemId);

        ItemProcess itemProcess = findItemProcess(itemId, itemProcessId);

        if (Boolean.TRUE.equals(itemProcess.getAddedToFlow())) {
            throw new InvalidItemProcessOperationException(
                    "A process that has entered the actual production flow cannot be removed."
            );
        }

        itemProcessRepository.delete(itemProcess);

        log.info(
                "Removed planned ItemProcess {} from Item {}",
                itemProcessId,
                itemId
        );

        // Close the sequence gap left by the deleted planned process.
        List<ItemProcess> remaining =
                itemProcessRepository
                        .findAllByItem_IdAndAddedToFlowFalseOrderByPlannedSequenceAscIdAsc(itemId);

        for (int index = 0; index < remaining.size(); index++) {
            remaining.get(index).setPlannedSequence(index + 1);
        }

        itemProcessRepository.saveAll(remaining);
    }

    // -------------------------------------------------------------------------
    // Actual production flow
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public ItemProcessResponseDto addProcessToFlow(
            Long itemId,
            Long itemProcessId,
            AddProcessToFlowRequestDto requestDto) {

        Item item = lockItem(itemId);
        validateJobNotCancelled(item);

        ItemProcess newProcess = findItemProcess(itemId, itemProcessId);

        if (Boolean.TRUE.equals(newProcess.getAddedToFlow())) {
            throw new InvalidItemProcessOperationException(
                    "This process has already entered the actual production flow."
            );
        }

        Vendor vendor = resolveVendor(requestDto);

        LocalDateTime now = LocalDateTime.now();

        Optional<ItemProcess> currentActive =
                itemProcessRepository.findFirstByItem_IdAndStatusOrderByActualSequenceDesc(
                        itemId,
                        ItemProcessStatus.IN_PROGRESS
                );

        currentActive.ifPresent(previousProcess -> {
            previousProcess.setStatus(ItemProcessStatus.COMPLETED);
            previousProcess.setCompletedAt(now);

            itemProcessRepository.save(previousProcess);

            log.info(
                    "Automatically completed previous process {} for Item {}",
                    previousProcess.getId(),
                    itemId
            );
        });

        Integer maxSequence =
                itemProcessRepository.findMaxActualSequenceByItemId(itemId);

        int nextSequence = maxSequence == null ? 1 : maxSequence + 1;

        newProcess.setAddedToFlow(true);
        newProcess.setActualSequence(nextSequence);
        newProcess.setExecutionType(requestDto.getExecutionType());
        newProcess.setVendor(vendor);
        newProcess.setStatus(ItemProcessStatus.IN_PROGRESS);
        newProcess.setStartedAt(now);
        newProcess.setCompletedAt(null);

        ItemProcess saved = itemProcessRepository.save(newProcess);

        log.info(
                "Added ItemProcess {} to production flow for Item {} at actual sequence {}",
                itemProcessId,
                itemId,
                nextSequence
        );

        return toResponseDto(saved);
    }

    @Override
    public List<ItemProcessResponseDto> getActualProductionFlow(Long itemId) {

        ensureItemExists(itemId);

        return itemProcessRepository
                .findAllByItem_IdAndAddedToFlowTrueOrderByActualSequenceAscIdAsc(itemId)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public List<ItemProcessResponseDto> getAllItemProcesses(Long itemId) {

        ensureItemExists(itemId);

        Comparator<ItemProcess> order = Comparator
                .comparing(ItemProcess::getAddedToFlow)
                .thenComparing(
                        ItemProcess::getPlannedSequence,
                        Comparator.nullsLast(Integer::compareTo)
                )
                .thenComparing(ItemProcess::getId);

        return itemProcessRepository.findAllByItem_Id(itemId)
                .stream()
                .sorted(order)
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public ItemProcessResponseDto getItemProcessById(
            Long itemId,
            Long itemProcessId) {

        ensureItemExists(itemId);

        return toResponseDto(findItemProcess(itemId, itemProcessId));
    }

    @Override
    public Optional<ItemProcessResponseDto> getCurrentActiveProcess(Long itemId) {

        ensureItemExists(itemId);

        return itemProcessRepository
                .findFirstByItem_IdAndStatusOrderByActualSequenceDesc(
                        itemId,
                        ItemProcessStatus.IN_PROGRESS
                )
                .map(this::toResponseDto);
    }

    // -------------------------------------------------------------------------
    // Execution assignment
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public ItemProcessResponseDto updateExecutionAssignment(
            Long itemId,
            Long itemProcessId,
            AddProcessToFlowRequestDto requestDto) {

        lockItem(itemId);

        ItemProcess itemProcess = findItemProcess(itemId, itemProcessId);

        if (!Boolean.TRUE.equals(itemProcess.getAddedToFlow())) {
            throw new InvalidItemProcessOperationException(
                    "Execution assignment can only be changed after the process enters the actual flow."
            );
        }

        if (itemProcess.getStatus() == ItemProcessStatus.COMPLETED) {
            throw new InvalidItemProcessOperationException(
                    "Execution assignment cannot be changed for a completed process."
            );
        }

        Vendor vendor = resolveVendor(requestDto);

        itemProcess.setExecutionType(requestDto.getExecutionType());
        itemProcess.setVendor(vendor);

        ItemProcess saved = itemProcessRepository.save(itemProcess);

        log.info(
                "Updated execution assignment for ItemProcess {}",
                itemProcessId
        );

        return toResponseDto(saved);
    }

    // -------------------------------------------------------------------------
    // Completion and notes
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public ItemProcessResponseDto completeProcess(
            Long itemId,
            Long itemProcessId) {

        lockItem(itemId);

        ItemProcess itemProcess = findItemProcess(itemId, itemProcessId);

        if (itemProcess.getStatus() != ItemProcessStatus.IN_PROGRESS) {
            throw new InvalidItemProcessOperationException(
                    "Only an IN_PROGRESS process can be manually completed."
            );
        }

        itemProcess.setStatus(ItemProcessStatus.COMPLETED);
        itemProcess.setCompletedAt(LocalDateTime.now());

        ItemProcess saved = itemProcessRepository.save(itemProcess);

        log.info(
                "Manually completed ItemProcess {} for Item {}",
                itemProcessId,
                itemId
        );

        return toResponseDto(saved);
    }

    @Override
    @Transactional
    public ItemProcessResponseDto updateNotes(
            Long itemId,
            Long itemProcessId,
            UpdateItemProcessRequestDto requestDto) {

        ItemProcess itemProcess = findItemProcess(itemId, itemProcessId);

        itemProcess.setNotes(normalizeNotes(requestDto.getNotes()));

        return toResponseDto(itemProcessRepository.save(itemProcess));
    }

    @Override
    public Optional<ItemProcessResponseDto> getNextPlannedProcess(Long itemId) {

        ensureItemExists(itemId);

        return itemProcessRepository
                .findAllByItem_IdAndAddedToFlowFalseOrderByPlannedSequenceAscIdAsc(itemId)
                .stream()
                .findFirst()
                .map(this::toResponseDto);
    }

    // -------------------------------------------------------------------------
    // Private helper methods
    // -------------------------------------------------------------------------

    private Item lockItem(Long itemId) {

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new InvalidItemProcessOperationException(
                        "Item not found with ID: " + itemId
                ));

        entityManager.lock(item, LockModeType.PESSIMISTIC_WRITE);

        return item;
    }

    private void ensureItemExists(Long itemId) {

        if (!itemRepository.existsById(itemId)) {
            throw new InvalidItemProcessOperationException(
                    "Item not found with ID: " + itemId
            );
        }
    }

    private Process findActiveProcess(Long processId) {

        Process process = processRepository.findById(processId)
                .orElseThrow(() -> new InvalidItemProcessOperationException(
                        "Process not found with ID: " + processId
                ));

        if (process.getStatus() != ProcessStatus.ACTIVE) {
            throw new InvalidItemProcessOperationException(
                    "Inactive processes cannot be assigned to an Item."
            );
        }

        return process;
    }

    private ItemProcess findItemProcess(Long itemId, Long itemProcessId) {

        return itemProcessRepository.findByIdAndItem_Id(itemProcessId, itemId)
                .orElseThrow(() -> new ItemProcessNotFoundException(
                        "ItemProcess " + itemProcessId
                                + " was not found for Item " + itemId
                ));
    }

    private Vendor resolveVendor(AddProcessToFlowRequestDto requestDto) {

        if (requestDto.getExecutionType() == null) {
            throw new InvalidItemProcessOperationException(
                    "Execution type is required."
            );
        }

        if (requestDto.getExecutionType() == ExecutionType.IN_HOUSE) {
            if (requestDto.getVendorId() != null) {
                throw new InvalidItemProcessOperationException(
                        "A vendor must not be assigned to an IN_HOUSE process."
                );
            }

            return null;
        }

        if (requestDto.getVendorId() == null) {
            throw new InvalidItemProcessOperationException(
                    "A vendor is required for an OUTSIDE process."
            );
        }

        Vendor vendor = vendorRepository.findById(requestDto.getVendorId())
                .orElseThrow(() -> new InvalidItemProcessOperationException(
                        "Vendor not found with ID: " + requestDto.getVendorId()
                ));

        if (vendor.getStatus() != VendorStatus.ACTIVE) {
            throw new InvalidItemProcessOperationException(
                    "An inactive vendor cannot be assigned to a process."
            );
        }

        return vendor;
    }

    private void validateJobNotCancelled(Item item) {

        if (item.getJob() != null
                && item.getJob().getStatus() == JobStatus.CANCELLED) {

            throw new InvalidItemProcessOperationException(
                    "Processes cannot enter production flow because the parent Job is cancelled."
            );
        }
    }

    private void validateProcessIds(List<Long> processIds) {

        if (processIds == null || processIds.isEmpty()) {
            throw new InvalidItemProcessOperationException(
                    "At least one Process ID is required."
            );
        }

        if (processIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new InvalidItemProcessOperationException(
                    "Process IDs must be positive values."
            );
        }
    }

    private String normalizeNotes(String notes) {

        if (notes == null) {
            return null;
        }

        String trimmed = notes.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }

    private ItemProcessResponseDto toResponseDto(ItemProcess itemProcess) {

        ItemProcessResponseDto response =
                modelMapper.map(itemProcess, ItemProcessResponseDto.class);

        response.setItemId(itemProcess.getItem().getId());
        response.setProcessId(itemProcess.getProcess().getId());
        response.setProcessName(itemProcess.getProcess().getName());

        if (itemProcess.getVendor() != null) {
            response.setVendorId(itemProcess.getVendor().getId());
            response.setVendorName(itemProcess.getVendor().getShopName());
        } else {
            response.setVendorId(null);
            response.setVendorName(null);
        }

        return response;
    }
}