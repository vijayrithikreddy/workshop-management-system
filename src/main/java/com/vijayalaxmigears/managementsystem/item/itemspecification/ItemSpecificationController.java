
package com.vijayalaxmigears.managementsystem.item.itemspecification;

import com.vijayalaxmigears.managementsystem.item.itemspecification.enums.SpecificationCategory;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationReorderDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemspecification.dto.ItemSpecificationUpdateDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items/{itemId}/specifications")
@RequiredArgsConstructor
public class ItemSpecificationController {

    private final ItemSpecificationService specificationService;

    // -------------------- Add Specification --------------------

    @PostMapping
    public ResponseEntity<ItemSpecificationResponseDTO> addSpecification(
            @PathVariable Long itemId,
            @Valid @RequestBody ItemSpecificationRequestDTO requestDTO
    ) {

        ItemSpecificationResponseDTO response =
                specificationService.addSpecification(
                        itemId,
                        requestDTO
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // -------------------- Retrieve All Specifications --------------------

    @GetMapping
    public ResponseEntity<List<ItemSpecificationResponseDTO>>
    getSpecifications(
            @PathVariable Long itemId
    ) {

        return ResponseEntity.ok(
                specificationService.getSpecifications(itemId)
        );
    }

    // -------------------- Retrieve Specification By ID --------------------

    @GetMapping("/{specificationId}")
    public ResponseEntity<ItemSpecificationResponseDTO>
    getSpecificationById(
            @PathVariable Long itemId,
            @PathVariable Long specificationId
    ) {

        return ResponseEntity.ok(
                specificationService.getSpecificationById(
                        itemId,
                        specificationId
                )
        );
    }

    // -------------------- Update Specification --------------------

    @PutMapping("/{specificationId}")
    public ResponseEntity<ItemSpecificationResponseDTO>
    updateSpecification(
            @PathVariable Long itemId,
            @PathVariable Long specificationId,
            @Valid @RequestBody ItemSpecificationUpdateDTO updateDTO
    ) {

        return ResponseEntity.ok(
                specificationService.updateSpecification(
                        itemId,
                        specificationId,
                        updateDTO
                )
        );
    }

    // -------------------- Delete Specification --------------------

    @DeleteMapping("/{specificationId}")
    public ResponseEntity<Void> deleteSpecification(
            @PathVariable Long itemId,
            @PathVariable Long specificationId
    ) {

        specificationService.deleteSpecification(
                itemId,
                specificationId
        );

        return ResponseEntity.noContent().build();
    }

    // -------------------- Filter By Category --------------------

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ItemSpecificationResponseDTO>>
    getSpecificationsByCategory(
            @PathVariable Long itemId,
            @PathVariable SpecificationCategory category
    ) {

        return ResponseEntity.ok(
                specificationService.getSpecificationsByCategory(
                        itemId,
                        category
                )
        );
    }

    // -------------------- Reorder Specifications --------------------

    @PatchMapping("/reorder")
    public ResponseEntity<List<ItemSpecificationResponseDTO>>
    reorderSpecifications(
            @PathVariable Long itemId,
            @Valid @RequestBody ItemSpecificationReorderDTO reorderDTO
    ) {

        return ResponseEntity.ok(
                specificationService.reorderSpecifications(
                        itemId,
                        reorderDTO
                )
        );
    }
}
