package com.vijayalaxmigears.managementsystem.process;

import com.vijayalaxmigears.managementsystem.process.dto.ProcessRequestDto;
import com.vijayalaxmigears.managementsystem.process.dto.ProcessResponseDto;
import com.vijayalaxmigears.managementsystem.process.enums.ProcessStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/processes")
@RequiredArgsConstructor
public class ProcessController {

    private final ProcessService processService;

    @PostMapping
    public ResponseEntity<ProcessResponseDto> createProcess(
            @Valid @RequestBody ProcessRequestDto requestDto) {

        ProcessResponseDto response = processService.createProcess(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProcessResponseDto> getProcessById(
            @PathVariable Long id) {

        return ResponseEntity.ok(processService.getProcessById(id));
    }

    @GetMapping
    public ResponseEntity<List<ProcessResponseDto>> getAllProcesses() {

        return ResponseEntity.ok(processService.getAllProcesses());
    }

    @GetMapping("/active")
    public ResponseEntity<List<ProcessResponseDto>> getActiveProcesses() {

        return ResponseEntity.ok(processService.getActiveProcesses());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProcessResponseDto>> getProcessesByStatus(
            @PathVariable ProcessStatus status) {

        return ResponseEntity.ok(processService.getProcessesByStatus(status));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProcessResponseDto> updateProcess(
            @PathVariable Long id,
            @Valid @RequestBody ProcessRequestDto requestDto) {

        return ResponseEntity.ok(processService.updateProcess(id, requestDto));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProcessResponseDto> changeProcessStatus(
            @PathVariable Long id,
            @RequestParam ProcessStatus status) {

        return ResponseEntity.ok(processService.changeProcessStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProcess(@PathVariable Long id) {

        processService.deleteProcess(id);

        return ResponseEntity.noContent().build();
    }
}