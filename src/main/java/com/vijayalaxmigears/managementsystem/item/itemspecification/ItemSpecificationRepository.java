
package com.vijayalaxmigears.managementsystem.item.itemspecification;

import com.vijayalaxmigears.managementsystem.item.itemspecification.ItemSpecification;
import com.vijayalaxmigears.managementsystem.item.itemspecification.enums.SpecificationCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemSpecificationRepository
        extends JpaRepository<ItemSpecification, Long> {

    // Retrieve all specifications with null display orders last.
    @Query("""
            SELECT s
            FROM ItemSpecification s
            WHERE s.item.id = :itemId
            ORDER BY
                CASE WHEN s.displayOrder IS NULL THEN 1 ELSE 0 END,
                s.displayOrder ASC,
                s.id ASC
            """)
    List<ItemSpecification> findAllByItemIdOrdered(
            @Param("itemId") Long itemId
    );

    // Retrieve one specification belonging to a specific Item.
    Optional<ItemSpecification> findByIdAndItemId(
            Long id,
            Long itemId
    );

    // Filter specifications by Item and category.
    List<ItemSpecification>
    findByItemIdAndCategoryOrderByDisplayOrderAscIdAsc(
            Long itemId,
            SpecificationCategory category
    );

    // Count specifications belonging to an Item.
    long countByItemId(Long itemId);

    // Check whether an Item has specifications.
    boolean existsByItemId(Long itemId);

    // Retrieve multiple specifications belonging to the same Item.
    List<ItemSpecification> findByItemIdAndIdIn(
            Long itemId,
            List<Long> ids
    );
}
