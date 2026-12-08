package com.vijayalaxmigears.managementsystem.process;

import com.vijayalaxmigears.managementsystem.process.dto.ProcessRequestDto;
import com.vijayalaxmigears.managementsystem.process.dto.ProcessResponseDto;
import com.vijayalaxmigears.managementsystem.process.enums.ProcessStatus;

import java.util.List;

public interface ProcessService {

    ProcessResponseDto createProcess(ProcessRequestDto requestDto);

    ProcessResponseDto getProcessById(Long id);

    List<ProcessResponseDto> getAllProcesses();

    List<ProcessResponseDto> getActiveProcesses();

    List<ProcessResponseDto> getProcessesByStatus(ProcessStatus status);

    ProcessResponseDto updateProcess(Long id, ProcessRequestDto requestDto);

    ProcessResponseDto changeProcessStatus(Long id, ProcessStatus status);

    void deleteProcess(Long id);
}