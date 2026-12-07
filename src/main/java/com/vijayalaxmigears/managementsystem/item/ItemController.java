
package com.vijayalaxmigears.managementsystem.item;

import com.vijayalaxmigears.managementsystem.item.dto.ItemInspectionUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemRequestDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemResponseDTO;
import com.vijayalaxmigears.managementsystem.item.dto.ItemUpdateDTO;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.enums.InspectionStatus;
import com.vijayalaxmigears.managementsystem.item.enums.MaterialType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    // -------------------- Create Item --------------------

    @PostMapping
    public ResponseEntity<ItemResponseDTO> createItem(
            @Valid @RequestBody ItemRequestDTO requestDTO
    ) {
        ItemResponseDTO response =
                itemService.createItem(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // -------------------- Retrieve All Items --------------------

    @GetMapping
    public ResponseEntity<List<ItemResponseDTO>> getAllItems() {

        return ResponseEntity.ok(
                itemService.getAllItems()
        );
    }

    // -------------------- Retrieve Item By ID --------------------

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponseDTO> getItemById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                itemService.getItemById(id)
        );
    }

    // -------------------- Retrieve Items By Job --------------------

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<ItemResponseDTO>> getItemsByJobId(
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(
                itemService.getItemsByJobId(jobId)
        );
    }

    // -------------------- Update Item --------------------

    @PutMapping("/{id}")
    public ResponseEntity<ItemResponseDTO> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemUpdateDTO updateDTO
    ) {
        return ResponseEntity.ok(
                itemService.updateItem(id, updateDTO)
        );
    }

    // -------------------- Update Item Inspection --------------------

    @PatchMapping("/{id}/inspection")
    public ResponseEntity<ItemResponseDTO> updateItemInspection(
            @PathVariable Long id,
            @Valid @RequestBody ItemInspectionUpdateDTO inspectionDTO
    ) {
        return ResponseEntity.ok(
                itemService.updateItemInspection(id, inspectionDTO)
        );
    }

    // -------------------- Delete Item --------------------

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeItem(
            @PathVariable Long id
    ) {
        itemService.removeItem(id);

        return ResponseEntity.noContent().build();
    }

    // -------------------- Filter By Gear Type --------------------

    @GetMapping("/gear-type/{gearType}")
    public ResponseEntity<List<ItemResponseDTO>> getItemsByGearType(
            @PathVariable GearType gearType
    ) {
        return ResponseEntity.ok(
                itemService.getItemsByGearType(gearType)
        );
    }

    // -------------------- Filter By Material Type --------------------

    @GetMapping("/material-type/{materialType}")
    public ResponseEntity<List<ItemResponseDTO>> getItemsByMaterialType(
            @PathVariable MaterialType materialType
    ) {
        return ResponseEntity.ok(
                itemService.getItemsByMaterialType(materialType)
        );
    }

    // -------------------- Filter By Inspection Status --------------------

    @GetMapping("/inspection-status/{status}")
    public ResponseEntity<List<ItemResponseDTO>> getItemsByInspectionStatus(
            @PathVariable("status") InspectionStatus status
    ) {
        return ResponseEntity.ok(
                itemService.getItemsByInspectionStatus(status)
        );
    }

    // -------------------- Filter By Job And Inspection Status --------------------

    @GetMapping("/job/{jobId}/inspection-status/{status}")
    public ResponseEntity<List<ItemResponseDTO>>
    getItemsByJobIdAndInspectionStatus(
            @PathVariable Long jobId,
            @PathVariable("status") InspectionStatus status
    ) {
        return ResponseEntity.ok(
                itemService.getItemsByJobIdAndInspectionStatus(
                        jobId,
                        status
                )
        );
    }

    // -------------------- Search By Item Name --------------------

    @GetMapping("/search")
    public ResponseEntity<List<ItemResponseDTO>> searchItems(
            @RequestParam("query") String query
    ) {
        return ResponseEntity.ok(
                itemService.searchItemsByName(query)
        );
    }

    // -------------------- Item Count By Job --------------------

    @GetMapping("/job/{jobId}/count")
    public ResponseEntity<Long> getItemCountByJobId(
            @PathVariable Long jobId
    ) {
        return ResponseEntity.ok(
                itemService.getItemCountByJobId(jobId)
        );
    }

    // -------------------- Filter By Job And Gear Type --------------------

    @GetMapping("/job/{jobId}/gear-type/{gearType}")
    public ResponseEntity<List<ItemResponseDTO>> getItemsByJobAndGearType(
            @PathVariable Long jobId,
            @PathVariable GearType gearType
    ) {
        return ResponseEntity.ok(
                itemService.getItemsByJobIdAndGearType(
                        jobId,
                        gearType
                )
        );
    }
}
