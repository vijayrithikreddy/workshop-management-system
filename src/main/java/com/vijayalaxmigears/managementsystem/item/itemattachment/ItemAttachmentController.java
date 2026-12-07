package com.vijayalaxmigears.managementsystem.item.itemattachment;

import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.ImageType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/items/{itemId}/attachments")
@RequiredArgsConstructor
public class ItemAttachmentController {

    private final ItemAttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ItemAttachmentResponseDTO> uploadImage(
            @PathVariable Long itemId,
            @RequestParam("file") MultipartFile file,
            @Valid @ModelAttribute ItemAttachmentRequestDTO requestDTO
    ) {
        ItemAttachmentResponseDTO response =
                attachmentService.uploadImage(itemId, file, requestDTO);

        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{attachmentId}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ItemAttachmentResponseDTO>> getAllAttachments(
            @PathVariable Long itemId
    ) {
        return ResponseEntity.ok(
                attachmentService.getAllAttachments(itemId)
        );
    }

    @GetMapping("/{attachmentId}")
    public ResponseEntity<ItemAttachmentResponseDTO> getAttachment(
            @PathVariable Long itemId,
            @PathVariable Long attachmentId
    ) {
        return ResponseEntity.ok(
                attachmentService.getAttachment(itemId, attachmentId)
        );
    }

    @GetMapping("/{attachmentId}/image")
    public ResponseEntity<Resource> getImage(
            @PathVariable Long itemId,
            @PathVariable Long attachmentId
    ) {
        ItemAttachmentResponseDTO metadata =
                attachmentService.getAttachment(itemId, attachmentId);

        Resource image =
                attachmentService.getImage(itemId, attachmentId);

        MediaType mediaType = switch (metadata.getFileType()) {
            case JPEG -> MediaType.IMAGE_JPEG;
            case PNG -> MediaType.IMAGE_PNG;
            case WEBP -> MediaType.parseMediaType("image/webp");
        };

        ContentDisposition disposition = ContentDisposition
                .inline()
                .filename(metadata.getFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString()
                )
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(image);
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long itemId,
            @PathVariable Long attachmentId
    ) {
        attachmentService.deleteAttachment(itemId, attachmentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/type/{attachmentType}")
    public ResponseEntity<List<ItemAttachmentResponseDTO>> getAttachmentsByType(
            @PathVariable Long itemId,
            @PathVariable AttachmentType attachmentType
    ) {
        return ResponseEntity.ok(
                attachmentService.getAttachmentsByType(
                        itemId,
                        attachmentType
                )
        );
    }
}