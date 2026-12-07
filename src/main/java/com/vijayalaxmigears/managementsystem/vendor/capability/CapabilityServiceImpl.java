package com.vijayalaxmigears.managementsystem.vendor.capability;

import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityRequestDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityResponseDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.dto.CapabilityUpdateDTO;
import com.vijayalaxmigears.managementsystem.vendor.capability.enums.CapabilityStatus;
import com.vijayalaxmigears.managementsystem.vendor.capability.exception.CapabilityAlreadyExistsException;
import com.vijayalaxmigears.managementsystem.vendor.capability.exception.CapabilityNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.modelmapper.ModelMapper;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CapabilityServiceImpl implements CapabilityService {

    private final CapabilityRepository capabilityRepository;
    private final ModelMapper modelMapper;

    // --------------------------------------------------
    // CREATE CAPABILITY
    // --------------------------------------------------

    @Override
    public CapabilityResponseDTO createCapability(
            CapabilityRequestDTO requestDTO) {

        log.info("Creating new capability");

        String normalizedName = normalizeName(requestDTO.getCapabilityName());

        checkDuplicateName(normalizedName, null);

        Capability capability = modelMapper.map(
                requestDTO,
                Capability.class
        );

        capability.setCapabilityName(normalizedName);
        capability.setStatus(CapabilityStatus.ACTIVE);

        Capability savedCapability = capabilityRepository.save(capability);

        log.info(
                "Capability created successfully with ID: {}",
                savedCapability.getId()
        );

        return toResponse(savedCapability);
    }

    // --------------------------------------------------
    // GET ALL CAPABILITIES
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CapabilityResponseDTO> getAllCapabilities() {

        log.info("Retrieving all capabilities");

        return capabilityRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // --------------------------------------------------
    // GET CAPABILITY BY ID
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public CapabilityResponseDTO getCapabilityById(Long id) {

        log.info("Retrieving capability with ID: {}", id);

        return toResponse(getCapabilityOrThrow(id));
    }

    // --------------------------------------------------
    // UPDATE CAPABILITY
    // --------------------------------------------------

    @Override
    public CapabilityResponseDTO updateCapability(
            Long id,
            CapabilityUpdateDTO updateDTO) {

        log.info("Updating capability with ID: {}", id);

        Capability existingCapability = getCapabilityOrThrow(id);

        String normalizedName = normalizeName(
                updateDTO.getCapabilityName()
        );

        checkDuplicateName(normalizedName, id);

        // Full replacement of editable fields only.
        // ID, status and timestamps remain unchanged.
        existingCapability.setCapabilityName(normalizedName);
        existingCapability.setDescription(updateDTO.getDescription());

        Capability updatedCapability =
                capabilityRepository.save(existingCapability);

        log.info(
                "Capability updated successfully with ID: {}",
                id
        );

        return toResponse(updatedCapability);
    }

    // --------------------------------------------------
    // UPDATE CAPABILITY STATUS
    // --------------------------------------------------

    @Override
    public CapabilityResponseDTO updateCapabilityStatus(
            Long id,
            CapabilityStatus status) {

        log.info("Updating capability status. ID: {}", id);

        Capability capability = getCapabilityOrThrow(id);

        capability.setStatus(status);

        Capability updatedCapability =
                capabilityRepository.save(capability);

        log.info(
                "Capability status updated. ID: {}, Status: {}",
                id,
                status
        );

        return toResponse(updatedCapability);
    }

    // --------------------------------------------------
    // SEARCH CAPABILITIES
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CapabilityResponseDTO> searchCapabilities(String query) {

        log.info("Searching capabilities");

        if (query == null || query.isBlank()) {
            log.debug("Empty capability search query");
            return getAllCapabilities();
        }

        String searchQuery = query.trim();

        return capabilityRepository
                .findByCapabilityNameContainingIgnoreCase(searchQuery)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // --------------------------------------------------
    // GET ACTIVE CAPABILITIES
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CapabilityResponseDTO> getActiveCapabilities() {

        log.info("Retrieving active capabilities");

        return capabilityRepository
                .findByStatusOrderByCapabilityNameAsc(
                        CapabilityStatus.ACTIVE
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // --------------------------------------------------
    // FILTER BY STATUS
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CapabilityResponseDTO> getCapabilitiesByStatus(
            CapabilityStatus status) {

        log.info("Filtering capabilities by status: {}", status);

        return capabilityRepository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private Capability getCapabilityOrThrow(Long id) {

        return capabilityRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Capability not found with ID: {}", id);
                    return new CapabilityNotFoundException(id);
                });
    }

    private String normalizeName(String name) {

        return name.trim();
    }

    private void checkDuplicateName(String name, Long currentId) {

        boolean duplicate;

        if (currentId == null) {
            duplicate = capabilityRepository
                    .existsByCapabilityNameIgnoreCase(name);
        } else {
            duplicate = capabilityRepository
                    .existsByCapabilityNameIgnoreCaseAndIdNot(
                            name,
                            currentId
                    );
        }

        if (duplicate) {
            log.warn("Duplicate capability name detected");
            throw new CapabilityAlreadyExistsException(name);
        }
    }

    private CapabilityResponseDTO toResponse(Capability capability) {

        return modelMapper.map(
                capability,
                CapabilityResponseDTO.class
        );
    }

    // --------------------------------------------------
    // INITIAL CAPABILITY DATA
    // --------------------------------------------------

    @EventListener(ApplicationReadyEvent.class)
    public void initializeDefaultCapabilities() {

        log.info("Checking initial capability data");

        List<String[]> defaultCapabilities = List.of(
                new String[]{"Material Supply", "Supply of raw materials"},
                new String[]{"Turning", "Turning operations"},
                new String[]{"Gear Cutting", "Gear cutting operations"},
                new String[]{"Keyway", "Keyway machining operations"},
                new String[]{"Tapping", "Thread tapping operations"},
                new String[]{"Hardening", "Heat treatment and hardening"},
                new String[]{"Grinding", "Grinding and finishing operations"},
                new String[]{"Straightening", "Straightening operations"},
                new String[]{"Other", "Other workshop services"}
        );

        int insertedCount = 0;

        for (String[] data : defaultCapabilities) {

            String name = data[0];

            if (!capabilityRepository.existsByCapabilityNameIgnoreCase(name)) {

                Capability capability = Capability.builder()
                        .capabilityName(name)
                        .description(data[1])
                        .status(CapabilityStatus.ACTIVE)
                        .build();

                capabilityRepository.save(capability);

                insertedCount++;
            }
        }

        log.info(
                "Initial capability data check completed. Inserted: {}",
                insertedCount
        );
    }
}