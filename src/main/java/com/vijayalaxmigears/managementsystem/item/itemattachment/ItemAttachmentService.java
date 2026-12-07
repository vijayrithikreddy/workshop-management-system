package com.vijayalaxmigears.managementsystem.item.itemattachment;

import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ItemAttachmentService {

    ItemAttachmentResponseDTO uploadImage(
            Long itemId,
            MultipartFile file,
            ItemAttachmentRequestDTO requestDTO
    );

    List<ItemAttachmentResponseDTO> getAllAttachments(Long itemId);

    ItemAttachmentResponseDTO getAttachment(
            Long itemId,
            Long attachmentId
    );

    Resource getImage(
            Long itemId,
            Long attachmentId
    );

    void deleteAttachment(
            Long itemId,
            Long attachmentId
    );

    List<ItemAttachmentResponseDTO> getAttachmentsByType(
            Long itemId,
            AttachmentType attachmentType
    );
}