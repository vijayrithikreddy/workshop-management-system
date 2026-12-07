package com.vijayalaxmigears.managementsystem.item.itemattachment.dto;

import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemAttachmentRequestDTO {

    @NotNull(message = "Attachment type is required")
    private AttachmentType attachmentType;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}