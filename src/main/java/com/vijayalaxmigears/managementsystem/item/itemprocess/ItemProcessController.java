package com.vijayalaxmigears.managementsystem.item.itemprocess;

import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.AddProcessToFlowRequestDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessRequestDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.ItemProcessResponseDto;
import com.vijayalaxmigears.managementsystem.item.itemprocess.dto.UpdateItemProcessRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items/{itemId}/processes")
@RequiredArgsConstructor
@Validated
public class ItemProcessController {

    private final ItemProcessService itemProcessService;

    // -------------------------------------------------------------------------
    // Planned process management
    // -------------------------------------------------------------------------

    @PostMapping
    public ResponseEntity<ItemProcessResponseDto> addPlannedProcess(
            @PathVariable Long itemId,
            @Valid @RequestBody ItemProcessRequestDto requestDto) {

        ItemProcessResponseDto response =
                itemProcessService.addPlannedProcess(itemId, requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<ItemProcessResponseDto>> addPlannedProcesses(
            @PathVariable Long itemId,
            @RequestBody @NotEmpty(message = "At least one Process ID is required")
            List<Long> processIds) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemProcessService.addPlannedProcesses(itemId, processIds));
    }

    @GetMapping
    public ResponseEntity<List<ItemProcessResponseDto>> getAllItemProcesses(
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                itemProcessService.getAllItemProcesses(itemId)
        );
    }

    @GetMapping("/planned")
    public ResponseEntity<List<ItemProcessResponseDto>> getPlannedProcesses(
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                itemProcessService.getPlannedProcesses(itemId)
        );
    }

    @PutMapping("/reorder")
    public ResponseEntity<List<ItemProcessResponseDto>> reorderPlannedProcesses(
            @PathVariable Long itemId,
            @RequestBody @NotEmpty(message = "Provide the planned ItemProcess IDs in the new order")
            List<Long> itemProcessIds) {

        return ResponseEntity.ok(
                itemProcessService.reorderPlannedProcesses(itemId, itemProcessIds)
        );
    }

    @DeleteMapping("/{processId}")
    public ResponseEntity<Void> removePlannedProcess(
            @PathVariable Long itemId,
            @PathVariable Long processId) {

        itemProcessService.removePlannedProcess(itemId, processId);

        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Actual production flow
    // -------------------------------------------------------------------------

    @GetMapping("/flow")
    public ResponseEntity<List<ItemProcessResponseDto>> getActualProductionFlow(
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                itemProcessService.getActualProductionFlow(itemId)
        );
    }

    @GetMapping("/active")
    public ResponseEntity<ItemProcessResponseDto> getCurrentActiveProcess(
            @PathVariable Long itemId) {

        return ResponseEntity.of(
                itemProcessService.getCurrentActiveProcess(itemId)
        );
    }

    @GetMapping("/next")
    public ResponseEntity<ItemProcessResponseDto> getNextPlannedProcess(
            @PathVariable Long itemId) {

        return ResponseEntity.of(
                itemProcessService.getNextPlannedProcess(itemId)
        );
    }

    @GetMapping("/{processId}")
    public ResponseEntity<ItemProcessResponseDto> getItemProcessById(
            @PathVariable Long itemId,
            @PathVariable Long processId) {

        return ResponseEntity.ok(
                itemProcessService.getItemProcessById(itemId, processId)
        );
    }

    @PatchMapping("/{processId}/add-to-flow")
    public ResponseEntity<ItemProcessResponseDto> addProcessToFlow(
            @PathVariable Long itemId,
            @PathVariable Long processId,
            @Valid @RequestBody AddProcessToFlowRequestDto requestDto) {

        return ResponseEntity.ok(
                itemProcessService.addProcessToFlow(itemId, processId, requestDto)
        );
    }

    @PatchMapping("/{processId}/execution")
    public ResponseEntity<ItemProcessResponseDto> updateExecutionAssignment(
            @PathVariable Long itemId,
            @PathVariable Long processId,
            @Valid @RequestBody AddProcessToFlowRequestDto requestDto) {

        return ResponseEntity.ok(
                itemProcessService.updateExecutionAssignment(
                        itemId,
                        processId,
                        requestDto
                )
        );
    }

    @PatchMapping("/{processId}/complete")
    public ResponseEntity<ItemProcessResponseDto> completeProcess(
            @PathVariable Long itemId,
            @PathVariable Long processId) {

        return ResponseEntity.ok(
                itemProcessService.completeProcess(itemId, processId)
        );
    }

    @PatchMapping("/{processId}/notes")
    public ResponseEntity<ItemProcessResponseDto> updateNotes(
            @PathVariable Long itemId,
            @PathVariable Long processId,
            @Valid @RequestBody UpdateItemProcessRequestDto requestDto) {

        return ResponseEntity.ok(
                itemProcessService.updateNotes(itemId, processId, requestDto)
        );
    }
}