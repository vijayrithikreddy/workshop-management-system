package com.vijayalaxmigears.managementsystem.item.itemattachment.dto;

import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.ImageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemAttachmentResponseDTO {

    private Long id;

    private Long itemId;

    private String fileName;

    private ImageType fileType;

    private AttachmentType attachmentType;

    private String description;

    private LocalDateTime uploadedAt;

    private String imageUrl;
}