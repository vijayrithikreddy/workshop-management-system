package com.vijayalaxmigears.managementsystem.item.itemprocess;

import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.AddProcessToFlowRequestDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessRequestDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessResponseDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.UpdateItemProcessRequestDto;

import java.util.List;
import java.util.Optional;

public interface ItemProcessService {

    // Planned process management

    ItemProcessResponseDto addPlannedProcess(
            Long itemId,
            ItemProcessRequestDto requestDto
    );

    List<ItemProcessResponseDto> addPlannedProcesses(
            Long itemId,
            List<Long> processIds
    );

    List<ItemProcessResponseDto> getPlannedProcesses(Long itemId);

    List<ItemProcessResponseDto> reorderPlannedProcesses(
            Long itemId,
            List<Long> itemProcessIds
    );

    void removePlannedProcess(Long itemId, Long itemProcessId);

    // Actual production flow

    ItemProcessResponseDto addProcessToFlow(
            Long itemId,
            Long itemProcessId,
            AddProcessToFlowRequestDto requestDto
    );

    List<ItemProcessResponseDto> getActualProductionFlow(Long itemId);

    List<ItemProcessResponseDto> getAllItemProcesses(Long itemId);

    ItemProcessResponseDto getItemProcessById(
            Long itemId,
            Long itemProcessId
    );

    Optional<ItemProcessResponseDto> getCurrentActiveProcess(Long itemId);

    // Execution assignment

    ItemProcessResponseDto updateExecutionAssignment(
            Long itemId,
            Long itemProcessId,
            AddProcessToFlowRequestDto requestDto
    );

    // Completion and notes

    ItemProcessResponseDto completeProcess(
            Long itemId,
            Long itemProcessId
    );

    ItemProcessResponseDto updateNotes(
            Long itemId,
            Long itemProcessId,
            UpdateItemProcessRequestDto requestDto
    );

    Optional<ItemProcessResponseDto> getNextPlannedProcess(Long itemId);
}