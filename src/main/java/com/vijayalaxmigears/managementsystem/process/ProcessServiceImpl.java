package com.vijayalaxmigears.managementsystem.process;

import com.vijayalaxmigears.managementsystem.process.dto.ProcessRequestDto;
import com.vijayalaxmigears.managementsystem.process.dto.ProcessResponseDto;
import com.vijayalaxmigears.managementsystem.process.enums.ProcessStatus;
import com.vijayalaxmigears.managementsystem.process.exception.DuplicateProcessException;
import com.vijayalaxmigears.managementsystem.process.exception.ProcessNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProcessServiceImpl implements ProcessService {

    private final ProcessRepository processRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public ProcessResponseDto createProcess(ProcessRequestDto requestDto) {

        String processName = normalizeName(requestDto.getName());

        log.debug("Attempting to create process: {}", processName);

        if (processRepository.findByNameIgnoreCase(processName).isPresent()) {
            log.warn("Duplicate process name detected: {}", processName);
            throw new DuplicateProcessException(
                    "A process with the name '" + processName + "' already exists."
            );
        }

        Process process = new Process();
        process.setName(processName);
        process.setDescription(normalizeDescription(requestDto.getDescription()));
        process.setStatus(ProcessStatus.ACTIVE);

        Process savedProcess = processRepository.save(process);

        log.info("Process created successfully with ID: {}", savedProcess.getId());

        return convertToResponseDto(savedProcess);
    }

    @Override
    public ProcessResponseDto getProcessById(Long id) {

        log.debug("Retrieving process with ID: {}", id);

        Process process = findProcessById(id);

        return convertToResponseDto(process);
    }

    @Override
    public List<ProcessResponseDto> getAllProcesses() {

        log.debug("Retrieving all processes");

        List<ProcessResponseDto> processes = processRepository.findAll()
                .stream()
                .map(this::convertToResponseDto)
                .toList();

        log.info("Retrieved {} processes", processes.size());

        return processes;
    }

    @Override
    public List<ProcessResponseDto> getActiveProcesses() {

        log.debug("Retrieving active processes");

        List<ProcessResponseDto> processes = processRepository
                .findAllByStatusOrderByNameAsc(ProcessStatus.ACTIVE)
                .stream()
                .map(this::convertToResponseDto)
                .toList();

        log.info("Retrieved {} active processes", processes.size());

        return processes;
    }

    @Override
    public List<ProcessResponseDto> getProcessesByStatus(ProcessStatus status) {

        log.debug("Retrieving processes with status: {}", status);

        List<ProcessResponseDto> processes = processRepository
                .findAllByStatus(status)
                .stream()
                .map(this::convertToResponseDto)
                .toList();

        log.info("Retrieved {} processes with status {}", processes.size(), status);

        return processes;
    }

    @Override
    @Transactional
    public ProcessResponseDto updateProcess(Long id, ProcessRequestDto requestDto) {

        log.debug("Attempting to update process with ID: {}", id);

        Process process = findProcessById(id);

        String updatedName = normalizeName(requestDto.getName());

        if (processRepository.existsByNameIgnoreCaseAndIdNot(updatedName, id)) {
            log.warn("Duplicate process name detected during update: {}", updatedName);
            throw new DuplicateProcessException(
                    "A process with the name '" + updatedName + "' already exists."
            );
        }

        process.setName(updatedName);
        process.setDescription(normalizeDescription(requestDto.getDescription()));

        Process updatedProcess = processRepository.save(process);

        log.info("Process updated successfully with ID: {}", id);

        return convertToResponseDto(updatedProcess);
    }

    @Override
    @Transactional
    public ProcessResponseDto changeProcessStatus(Long id, ProcessStatus status) {

        log.debug("Changing status of process ID {} to {}", id, status);

        Process process = findProcessById(id);

        process.setStatus(status);

        Process updatedProcess = processRepository.save(process);

        log.info("Process ID {} status changed to {}", id, status);

        return convertToResponseDto(updatedProcess);
    }

    @Override
    @Transactional
    public void deleteProcess(Long id) {

        log.debug("Checking whether process ID {} can be deleted", id);

        findProcessById(id);

        log.warn(
                "Deletion blocked for process ID {} because ItemProcess usage validation is not implemented",
                id
        );

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Process deletion is currently unavailable. The ItemProcess module and process usage validation must be implemented first. You can deactivate this process instead."
        );
    }

    private Process findProcessById(Long id) {

        return processRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Process not found with ID: {}", id);
                    return new ProcessNotFoundException(id);
                });
    }

    private ProcessResponseDto convertToResponseDto(Process process) {

        return modelMapper.map(process, ProcessResponseDto.class);
    }

    private String normalizeName(String name) {

        return name.trim();
    }

    private String normalizeDescription(String description) {

        if (description == null) {
            return null;
        }

        String trimmedDescription = description.trim();

        return trimmedDescription.isEmpty() ? null : trimmedDescription;
    }
}