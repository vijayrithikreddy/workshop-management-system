/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.vijayalaxmigears.managementsystem.item.Item
 *  com.vijayalaxmigears.managementsystem.item.enums.GearType
 *  com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentRequestDTO
 *  com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentResponseDTO
 *  com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType
 *  com.vijayalaxmigears.managementsystem.item.itemattachment.enums.ImageType
 *  com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidImageFileException
 *  com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidItemAttachmentOperationException
 *  com.vijayalaxmigears.managementsystem.item.process.ProcessMaster
 *  com.vijayalaxmigears.managementsystem.job.Job
 *  org.assertj.core.api.AbstractThrowableAssert
 *  org.assertj.core.api.Assertions
 *  org.junit.jupiter.api.Test
 *  org.springframework.core.io.Resource
 *  org.springframework.mock.web.MockMultipartFile
 *  org.springframework.web.multipart.MultipartFile
 */
package com.vijayalaxmigears.managementsystem.integration;

import com.vijayalaxmigears.managementsystem.integration.IntegrationTestSupport;
import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.enums.GearType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.ImageType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidImageFileException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidItemAttachmentOperationException;
import com.vijayalaxmigears.managementsystem.item.process.ProcessMaster;
import com.vijayalaxmigears.managementsystem.job.Job;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

class AttachmentIntegrationTests
extends IntegrationTestSupport {
    AttachmentIntegrationTests() {
    }

    @Test
    void validPngIsStoredAndMetadataNeverExposesStoragePath() throws IOException {
        Job draft = this.createDraftJob(this.createCustomer("Attachment Customer"));
        Item item = this.createItem(draft, "Attachment Gear", GearType.SPUR, 1, "200.00");
        MockMultipartFile file = this.pngFile("customer-drawing.png");
        ItemAttachmentResponseDTO response = this.attachmentService.uploadImage(item.getId(), (MultipartFile)file, ItemAttachmentRequestDTO.builder().attachmentType(AttachmentType.CUSTOMER_DRAWING).description("Customer supplied drawing").build());
        Assertions.assertThat((Long)response.getId()).isNotNull();
        Assertions.assertThat((Long)response.getItemId()).isEqualTo((Object)item.getId());
        Assertions.assertThat((String)response.getFileName()).isEqualTo("customer-drawing.png");
        Assertions.assertThat((Comparable)response.getFileType()).isEqualTo((Object)ImageType.PNG);
        Assertions.assertThat((Comparable)response.getAttachmentType()).isEqualTo((Object)AttachmentType.CUSTOMER_DRAWING);
        Assertions.assertThat((String)response.getImageUrl()).isEqualTo("/api/items/" + item.getId() + "/attachments/" + response.getId() + "/image");
        Assertions.assertThat((List)this.attachmentService.getAllAttachments(item.getId())).hasSize(1);
        Resource storedImage = this.attachmentService.getImage(item.getId(), response.getId());
        Assertions.assertThat((boolean)storedImage.exists()).isTrue();
        Assertions.assertThat((long)storedImage.contentLength()).isGreaterThan(0L);
    }

    @Test
    void nonImageContentAndEmptyFilesAreRejected() throws IOException {
        Job draft = this.createDraftJob(this.createCustomer("Invalid Attachment Customer"));
        Item item = this.createItem(draft, "Invalid Attachment Gear", GearType.SPUR, 1, "200.00");
        MockMultipartFile disguisedText = new MockMultipartFile("file", "drawing.png", "image/png", "this is not an image".getBytes());
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.attachmentService.uploadImage(item.getId(), (MultipartFile)disguisedText, this.request())).isInstanceOf(InvalidImageFileException.class)).hasMessageContaining("Only JPEG, PNG and WEBP");
        MockMultipartFile empty = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.attachmentService.uploadImage(item.getId(), (MultipartFile)empty, this.request())).isInstanceOf(InvalidImageFileException.class)).hasMessageContaining("cannot be empty");
    }

    @Test
    void cancelledJobsCannotReceiveAttachments() throws IOException {
        Job draft = this.createDraftJob(this.createCustomer("Cancelled Attachment Customer"));
        Item item = this.createItem(draft, "Cancelled Gear", GearType.SPUR, 1, "200.00");
        ProcessMaster turning = this.processMaster("Test Attachment Turning");
        this.planProcesses(item.getId(), turning);
        this.register(draft);
        this.jobService.cancelJob(draft.getId());
        ((AbstractThrowableAssert)Assertions.assertThatThrownBy(() -> this.attachmentService.uploadImage(item.getId(), (MultipartFile)this.pngFile("late-photo.png"), this.request())).isInstanceOf(InvalidItemAttachmentOperationException.class)).hasMessageContaining("cancelled Job");
    }

    private ItemAttachmentRequestDTO request() {
        return ItemAttachmentRequestDTO.builder().attachmentType(AttachmentType.SAMPLE_PHOTO).build();
    }

    private MockMultipartFile pngFile(String name) throws IOException {
        BufferedImage image = new BufferedImage(2, 2, 1);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write((RenderedImage)image, "png", output);
        return new MockMultipartFile("file", name, "image/png", output.toByteArray());
    }
}

