package com.vijayalaxmigears.managementsystem.item.itemattachment;

import com.vijayalaxmigears.managementsystem.item.Item;
import com.vijayalaxmigears.managementsystem.item.ItemRepository;
import com.vijayalaxmigears.managementsystem.item.exception.ItemNotFoundException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentRequestDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.dto.ItemAttachmentResponseDTO;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.AttachmentType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.enums.ImageType;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidImageFileException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.InvalidItemAttachmentOperationException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.ItemAttachmentNotFoundException;
import com.vijayalaxmigears.managementsystem.item.itemattachment.exception.ItemAttachmentStorageException;
import com.vijayalaxmigears.managementsystem.job.enums.JobStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ItemAttachmentServiceImpl implements ItemAttachmentService {

    private static final int MAX_IMAGE_WIDTH = 12000;
    private static final int MAX_IMAGE_HEIGHT = 12000;
    private static final long MAX_IMAGE_PIXELS = 40_000_000L;

    private final ItemAttachmentRepository attachmentRepository;
    private final ItemRepository itemRepository;
    private final ModelMapper modelMapper;

    @Value("${app.file-storage.item-attachments-dir:}")
    private String storageDirectory;

    @Value("${app.file-storage.max-image-size-bytes:10485760}")
    private long maxImageSize;

    @Override
    @Transactional
    public ItemAttachmentResponseDTO uploadImage(
            Long itemId,
            MultipartFile file,
            ItemAttachmentRequestDTO requestDTO
    ) {
        Item item = findItem(itemId);
        validateUploadAllowed(item);

        if (requestDTO == null || requestDTO.getAttachmentType() == null) {
            throw new InvalidImageFileException("Attachment type is required");
        }

        if (file == null || file.isEmpty()) {
            throw new InvalidImageFileException("Uploaded image cannot be empty");
        }

        if (file.getSize() > maxImageSize) {
            throw new InvalidImageFileException(
                    "Image exceeds the maximum allowed size of "
                            + maxImageSize + " bytes"
            );
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || originalFileName.isBlank()) {
            originalFileName = "uploaded-image";
        }

        if (originalFileName.length() > 255) {
            throw new InvalidImageFileException(
                    "Original filename cannot exceed 255 characters"
            );
        }

        Path itemDirectory = createItemDirectory(itemId);
        String temporaryName = ".upload-" + UUID.randomUUID() + ".tmp";
        Path temporaryPath = itemDirectory.resolve(temporaryName);

        Path finalPath = null;

        try {
            Files.copy(
                    file.getInputStream(),
                    temporaryPath,
                    StandardCopyOption.COPY_ATTRIBUTES
            );

            long actualSize = Files.size(temporaryPath);

            if (actualSize == 0 || actualSize > maxImageSize) {
                throw new InvalidImageFileException(
                        "Uploaded image is empty or exceeds the maximum size"
                );
            }

            ImageType imageType = detectAndValidateImage(temporaryPath);

            String extension = getExtension(imageType);
            String storedFileName = UUID.randomUUID() + extension;

            finalPath = itemDirectory.resolve(storedFileName).normalize();

            if (!finalPath.startsWith(itemDirectory)) {
                throw new ItemAttachmentStorageException(
                        "Invalid attachment storage path"
                );
            }

            moveWithoutOverwrite(temporaryPath, finalPath);

            ItemAttachment attachment = ItemAttachment.builder()
                    .item(item)
                    .fileName(originalFileName)
                    .storedFileName(storedFileName)
                    .storagePath(finalPath.toString())
                    .fileType(imageType)
                    .attachmentType(requestDTO.getAttachmentType())
                    .description(requestDTO.getDescription())
                    .build();

            Path storedFileForRollback = finalPath;

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCompletion(int status) {
                            if (status != STATUS_COMMITTED) {
                                deleteQuietly(storedFileForRollback);
                            }
                        }
                    }
            );

            ItemAttachment saved = attachmentRepository.save(attachment);

            log.info(
                    "Image uploaded for itemId={}, attachmentId={}",
                    itemId,
                    saved.getId()
            );

            return toResponseDTO(saved);

        } catch (InvalidImageFileException ex) {
            deleteQuietly(temporaryPath);
            if (finalPath != null) {
                deleteQuietly(finalPath);
            }
            throw ex;

        } catch (IOException ex) {
            deleteQuietly(temporaryPath);
            if (finalPath != null) {
                deleteQuietly(finalPath);
            }

            throw new ItemAttachmentStorageException(
                    "Unable to store uploaded image",
                    ex
            );

        } catch (RuntimeException ex) {
            deleteQuietly(temporaryPath);
            if (finalPath != null) {
                deleteQuietly(finalPath);
            }
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemAttachmentResponseDTO> getAllAttachments(Long itemId) {
        findItem(itemId);

        return attachmentRepository
                .findByItem_IdOrderByUploadedAtDescIdDesc(itemId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ItemAttachmentResponseDTO getAttachment(
            Long itemId,
            Long attachmentId
    ) {
        findItem(itemId);

        ItemAttachment attachment = findAttachment(itemId, attachmentId);

        return toResponseDTO(attachment);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getImage(Long itemId, Long attachmentId) {
        findItem(itemId);

        ItemAttachment attachment = findAttachment(itemId, attachmentId);
        Path path = resolveStoredFile(attachment, itemId, true);

        if (!Files.isReadable(path)) {
            throw new ItemAttachmentStorageException(
                    "Stored image is not readable"
            );
        }

        return new FileSystemResource(path);
    }

    @Override
    @Transactional
    public void deleteAttachment(Long itemId, Long attachmentId) {
        Item item = findItem(itemId);
        validateDeletionAllowed(item);

        ItemAttachment attachment = findAttachment(itemId, attachmentId);
        Path originalPath = resolveStoredFile(attachment, itemId, false);

        Path stagedPath = null;

        try {
            if (Files.exists(originalPath)) {
                stagedPath = originalPath.resolveSibling(
                        ".deleting-" + UUID.randomUUID()
                );

                moveWithoutOverwrite(originalPath, stagedPath);
            } else {
                log.warn(
                        "Physical attachment file is missing. itemId={}, attachmentId={}",
                        itemId,
                        attachmentId
                );
            }

            Path stagedFile = stagedPath;
            Path originalFile = originalPath;

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            if (stagedFile != null) {
                                deleteQuietly(stagedFile);
                            }
                        }

                        @Override
                        public void afterCompletion(int status) {
                            if (status != STATUS_COMMITTED && stagedFile != null) {
                                try {
                                    if (Files.exists(stagedFile)
                                            && !Files.exists(originalFile)) {
                                        moveWithoutOverwrite(
                                                stagedFile,
                                                originalFile
                                        );
                                    }
                                } catch (IOException ex) {
                                    log.error(
                                            "Could not restore staged attachment file after rollback",
                                            ex
                                    );
                                }
                            }
                        }
                    }
            );

            attachmentRepository.delete(attachment);

            log.info(
                    "Attachment deletion scheduled. itemId={}, attachmentId={}",
                    itemId,
                    attachmentId
            );

        } catch (IOException ex) {
            throw new ItemAttachmentStorageException(
                    "Unable to stage attachment file for deletion",
                    ex
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemAttachmentResponseDTO> getAttachmentsByType(
            Long itemId,
            AttachmentType attachmentType
    ) {
        findItem(itemId);

        if (attachmentType == null) {
            throw new InvalidItemAttachmentOperationException(
                    "Attachment type is required"
            );
        }

        return attachmentRepository
                .findByItem_IdAndAttachmentTypeOrderByUploadedAtDescIdDesc(
                        itemId,
                        attachmentType
                )
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private Item findItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
    }

    private ItemAttachment findAttachment(Long itemId, Long attachmentId) {
        return attachmentRepository
                .findByIdAndItem_Id(attachmentId, itemId)
                .orElseThrow(() -> new ItemAttachmentNotFoundException(
                        "Attachment " + attachmentId
                                + " was not found for item " + itemId
                ));
    }

    private void validateUploadAllowed(Item item) {
        if (item.getJob() == null) {
            throw new InvalidItemAttachmentOperationException(
                    "The Item is not associated with a Job"
            );
        }

        if (item.getJob().getStatus() == JobStatus.CANCELLED) {
            throw new InvalidItemAttachmentOperationException(
                    "Cannot upload attachments to an Item belonging to a cancelled Job"
            );
        }
    }

    private void validateDeletionAllowed(Item item) {
        if (item.getJob() == null
                || item.getJob().getStatus() != JobStatus.DRAFT) {
            throw new InvalidItemAttachmentOperationException(
                    "Attachments can only be deleted while the parent Job is in DRAFT status"
            );
        }
    }

    private Path createItemDirectory(Long itemId) {
        try {
            Path root = getConfiguredRoot();
            Files.createDirectories(root);

            if (Files.isSymbolicLink(root)) {
                throw new ItemAttachmentStorageException(
                        "Storage root cannot be a symbolic link"
                );
            }

            Path realRoot = root.toRealPath();
            Path itemDirectory = realRoot.resolve("item-" + itemId).normalize();

            if (!itemDirectory.startsWith(realRoot)) {
                throw new ItemAttachmentStorageException(
                        "Invalid Item storage directory"
                );
            }

            if (Files.isSymbolicLink(itemDirectory)) {
                throw new ItemAttachmentStorageException(
                        "Item storage directory cannot be a symbolic link"
                );
            }

            Files.createDirectories(itemDirectory);

            Path realItemDirectory = itemDirectory.toRealPath();

            if (!realItemDirectory.startsWith(realRoot)) {
                throw new ItemAttachmentStorageException(
                        "Item storage directory is outside the configured root"
                );
            }

            return realItemDirectory;

        } catch (IOException ex) {
            throw new ItemAttachmentStorageException(
                    "Unable to create Item attachment directory",
                    ex
            );
        }
    }

    private Path getConfiguredRoot() {
        if (storageDirectory == null || storageDirectory.isBlank()) {
            throw new ItemAttachmentStorageException(
                    "Item attachment storage directory is not configured"
            );
        }

        return Path.of(storageDirectory).toAbsolutePath().normalize();
    }

    private Path resolveStoredFile(
            ItemAttachment attachment,
            Long itemId,
            boolean requireExistingFile
    ) {
        try {
            Path root = getConfiguredRoot();

            if (!Files.exists(root)) {
                throw new ItemAttachmentStorageException(
                        "Attachment storage root does not exist"
                );
            }

            Path realRoot = root.toRealPath();
            Path expectedDirectory = realRoot.resolve("item-" + itemId).normalize();

            Path storedPath = Path.of(attachment.getStoragePath())
                    .toAbsolutePath()
                    .normalize();

            if (!storedPath.startsWith(expectedDirectory)
                    || !expectedDirectory.equals(storedPath.getParent())
                    || !storedPath.getFileName().toString()
                    .equals(attachment.getStoredFileName())) {
                throw new ItemAttachmentStorageException(
                        "Attachment path failed storage validation"
                );
            }

            if (Files.isSymbolicLink(storedPath)) {
                throw new ItemAttachmentStorageException(
                        "Symbolic links are not permitted for attachment files"
                );
            }

            if (requireExistingFile) {
                if (!Files.exists(storedPath)) {
                    throw new ItemAttachmentStorageException(
                            "The physical image file is missing from storage"
                    );
                }

                Path realFile = storedPath.toRealPath();

                if (!realFile.startsWith(realRoot)
                        || !expectedDirectory.equals(realFile.getParent())) {
                    throw new ItemAttachmentStorageException(
                            "Attachment file is outside the permitted storage directory"
                    );
                }

                return realFile;
            }

            return storedPath;

        } catch (IOException ex) {
            throw new ItemAttachmentStorageException(
                    "Unable to resolve attachment storage path",
                    ex
            );
        }
    }

    private ImageType detectAndValidateImage(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);

        if (bytes.length < 12) {
            throw new InvalidImageFileException("Invalid or corrupted image file");
        }

        ImageType type;
        int width;
        int height;

        if (isPng(bytes)) {
            type = ImageType.PNG;
            width = readIntBigEndian(bytes, 16);
            height = readIntBigEndian(bytes, 20);

        } else if (isJpeg(bytes)) {
            type = ImageType.JPEG;

            try (ImageInputStream input =
                         ImageIO.createImageInputStream(file.toFile())) {

                if (input == null) {
                    throw new InvalidImageFileException(
                            "Unable to inspect JPEG image"
                    );
                }

                Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

                if (!readers.hasNext()) {
                    throw new InvalidImageFileException(
                            "Invalid or corrupted JPEG image"
                    );
                }

                ImageReader reader = readers.next();

                try {
                    reader.setInput(input, true, true);
                    width = reader.getWidth(0);
                    height = reader.getHeight(0);
                } finally {
                    reader.dispose();
                }
            }

        } else if (isWebp(bytes)) {
            type = ImageType.WEBP;

            int[] dimensions = readWebpDimensions(bytes);
            width = dimensions[0];
            height = dimensions[1];

        } else {
            throw new InvalidImageFileException(
                    "Only JPEG, PNG and WEBP images are supported"
            );
        }

        validateDimensions(width, height);

        return type;
    }

    private boolean isPng(byte[] bytes) {
        byte[] signature = {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A
        };

        for (int i = 0; i < signature.length; i++) {
            if (bytes[i] != signature[i]) {
                return false;
            }
        }

        return true;
    }

    private boolean isJpeg(byte[] bytes) {
        return (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF;
    }

    private boolean isWebp(byte[] bytes) {
        return bytes[0] == 'R'
                && bytes[1] == 'I'
                && bytes[2] == 'F'
                && bytes[3] == 'F'
                && bytes[8] == 'W'
                && bytes[9] == 'E'
                && bytes[10] == 'B'
                && bytes[11] == 'P';
    }

    private int[] readWebpDimensions(byte[] bytes) {
        int offset = 12;

        while (offset + 8 <= bytes.length) {
            String chunk = new String(
                    bytes,
                    offset,
                    4,
                    java.nio.charset.StandardCharsets.US_ASCII
            );

            long chunkSize = Integer.toUnsignedLong(
                    ByteBuffer.wrap(bytes, offset + 4, 4)
                            .order(ByteOrder.LITTLE_ENDIAN)
                            .getInt()
            );

            int data = offset + 8;

            if (chunkSize > bytes.length - data) {
                break;
            }

            if ("VP8X".equals(chunk) && chunkSize >= 10) {
                int width = 1
                        + unsigned(bytes[data + 4])
                        + (unsigned(bytes[data + 5]) << 8)
                        + (unsigned(bytes[data + 6]) << 16);

                int height = 1
                        + unsigned(bytes[data + 7])
                        + (unsigned(bytes[data + 8]) << 8)
                        + (unsigned(bytes[data + 9]) << 16);

                return new int[]{width, height};
            }

            if ("VP8 ".equals(chunk) && chunkSize >= 10) {
                if (unsigned(bytes[data + 3]) == 0x9D
                        && unsigned(bytes[data + 4]) == 0x01
                        && unsigned(bytes[data + 5]) == 0x2A) {

                    int width = (unsigned(bytes[data + 6])
                            | (unsigned(bytes[data + 7]) << 8)) & 0x3FFF;

                    int height = (unsigned(bytes[data + 8])
                            | (unsigned(bytes[data + 9]) << 8)) & 0x3FFF;

                    return new int[]{width, height};
                }
            }

            if ("VP8L".equals(chunk) && chunkSize >= 5
                    && unsigned(bytes[data]) == 0x2F) {

                int b1 = unsigned(bytes[data + 1]);
                int b2 = unsigned(bytes[data + 2]);
                int b3 = unsigned(bytes[data + 3]);
                int b4 = unsigned(bytes[data + 4]);

                int width = 1 + b1 + ((b2 & 0x3F) << 8);
                int height = 1 + ((b2 & 0xC0) >> 6)
                        + (b3 << 2)
                        + ((b4 & 0x0F) << 10);

                return new int[]{width, height};
            }

            long next = data + chunkSize + (chunkSize & 1);

            if (next > Integer.MAX_VALUE) {
                break;
            }

            offset = (int) next;
        }

        throw new InvalidImageFileException(
                "Invalid or unsupported WEBP image content"
        );
    }

    private int unsigned(byte value) {
        return value & 0xFF;
    }

    private int readIntBigEndian(byte[] bytes, int offset) {
        if (offset + 4 > bytes.length) {
            throw new InvalidImageFileException("Invalid image dimensions");
        }

        return ByteBuffer.wrap(bytes, offset, 4)
                .order(ByteOrder.BIG_ENDIAN)
                .getInt();
    }

    private void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0
                || width > MAX_IMAGE_WIDTH
                || height > MAX_IMAGE_HEIGHT
                || (long) width * height > MAX_IMAGE_PIXELS) {
            throw new InvalidImageFileException(
                    "Image dimensions exceed the permitted limits"
            );
        }
    }

    private String getExtension(ImageType imageType) {
        return switch (imageType) {
            case JPEG -> ".jpg";
            case PNG -> ".png";
            case WEBP -> ".webp";
        };
    }

    private void moveWithoutOverwrite(Path source, Path target)
            throws IOException {

        if (Files.exists(target)) {
            throw new FileAlreadyExistsException(target.toString());
        }

        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(source, target);
        }
    }

    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            log.error("Unable to clean up attachment file", ex);
        }
    }

    private ItemAttachmentResponseDTO toResponseDTO(ItemAttachment attachment) {
        ItemAttachmentResponseDTO dto =
                modelMapper.map(attachment, ItemAttachmentResponseDTO.class);

        dto.setItemId(attachment.getItem().getId());
        dto.setImageUrl(
                "/api/items/" + attachment.getItem().getId()
                        + "/attachments/" + attachment.getId() + "/image"
        );

        return dto;
    }
}