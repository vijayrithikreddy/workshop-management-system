package com.vijayalaxmigears.managementsystem.item.itemprocess;

import com.vijayalaxmigears.managementsystem.item.itemprocess.enums.ItemProcessStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemProcessRepository extends JpaRepository<ItemProcess, Long> {

    List<ItemProcess> findAllByItem_IdOrderByPlannedSequenceAscIdAsc(Long itemId);

    List<ItemProcess> findAllByItem_IdAndAddedToFlowFalseOrderByPlannedSequenceAscIdAsc(
            Long itemId
    );

    List<ItemProcess> findAllByItem_IdAndAddedToFlowTrueOrderByActualSequenceAscIdAsc(
            Long itemId
    );

    List<ItemProcess> findAllByItem_Id(Long itemId);

    Optional<ItemProcess> findByIdAndItem_Id(Long id, Long itemId);

    boolean existsByItem_IdAndProcess_Id(Long itemId, Long processId);

    Optional<ItemProcess> findFirstByItem_IdAndStatusOrderByActualSequenceDesc(
            Long itemId,
            ItemProcessStatus status
    );

    @Query("""
            SELECT MAX(ip.actualSequence)
            FROM ItemProcess ip
            WHERE ip.item.id = :itemId
              AND ip.addedToFlow = true
            """)
    Integer findMaxActualSequenceByItemId(@Param("itemId") Long itemId);

    @Query("""
            SELECT MAX(ip.plannedSequence)
            FROM ItemProcess ip
            WHERE ip.item.id = :itemId
              AND ip.addedToFlow = false
            """)
    Integer findMaxPlannedSequenceByItemId(@Param("itemId") Long itemId);

    boolean existsByItem_Id(Long itemId);

    List<ItemProcess> findAllByStatus(ItemProcessStatus status);
}