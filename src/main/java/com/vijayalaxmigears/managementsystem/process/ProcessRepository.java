package com.vijayalaxmigears.managementsystem.process;

import com.vijayalaxmigears.managementsystem.process.enums.ProcessStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProcessRepository extends JpaRepository<Process, Long> {

    Optional<Process> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Process> findAllByStatus(ProcessStatus status);

    List<Process> findAllByStatusOrderByNameAsc(ProcessStatus status);
}