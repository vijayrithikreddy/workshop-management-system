package com.vijayalaxmigears.managementsystem.item.itemattachment;

import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemAttachmentRepository
        extends JpaRepository<ItemAttachment, Long> {

    @EntityGraph(attributePaths = "item")
    List<ItemAttachment> findByItem_IdOrderByUploadedAtDescIdDesc(Long itemId);

    @EntityGraph(attributePaths = "item")
    Optional<ItemAttachment> findByIdAndItem_Id(Long id, Long itemId);

    @EntityGraph(attributePaths = "item")
    List<ItemAttachment> findByItem_IdAndAttachmentTypeOrderByUploadedAtDescIdDesc(
            Long itemId,
            AttachmentType attachmentType
    );

    long countByItem_Id(Long itemId);

    boolean existsByIdAndItem_Id(Long id, Long itemId);

    Optional<ItemAttachment> findByStoredFileName(String storedFileName);
}