package com.sky.controller.common;

import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/common")
@Tag(name = "Common File API")
@Slf4j
public class CommonController {

    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final String DEFAULT_URL_PREFIX = "/upload/";
    private static final Set<String> ALLOWED_FILE_EXTENSIONS = Set.of(
            ".txt", ".pdf", ".csv", ".doc", ".docx", ".xls", ".xlsx",
            ".jpg", ".jpeg", ".png", ".gif", ".webp"
    );
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp"
    );

    @Value("${sky.upload.path}")
    private String uploadPath;

    @Value("${sky.upload.url-prefix}")
    private String urlPrefix;

    @PostMapping("/upload")
    @Operation(summary = "Upload a common file")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        return storeFile(file, ALLOWED_FILE_EXTENSIONS, null);
    }

    @PostMapping("/upload/image")
    @Operation(summary = "Upload an image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        return storeFile(file, ALLOWED_IMAGE_EXTENSIONS, MAX_IMAGE_SIZE);
    }

    @GetMapping("/download")
    @Operation(summary = "Download an uploaded file")
    public void download(@RequestParam("name") String fileName, HttpServletResponse response) throws IOException {
        log.info("download file: {}", fileName);

        try {
            Path filePath = resolveUploadDirectory().resolve(normalizeFileName(fileName)).normalize();
            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String contentType = Files.probeContentType(filePath);
            response.setContentType(StringUtils.hasText(contentType) ? contentType : MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setContentLengthLong(Files.size(filePath));
            response.setHeader(
                    "Content-Disposition",
                    ContentDisposition.attachment()
                            .filename(filePath.getFileName().toString(), StandardCharsets.UTF_8)
                            .build()
                            .toString()
            );

            try (InputStream inputStream = Files.newInputStream(filePath);
                 OutputStream outputStream = response.getOutputStream()) {
                inputStream.transferTo(outputStream);
                outputStream.flush();
            }
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        }
    }

    private Result<String> storeFile(MultipartFile file, Set<String> allowedExtensions, Long maxSize) {
        log.info(
                "handling upload request, originalFilename={}, size={}",
                file == null ? null : file.getOriginalFilename(),
                file == null ? null : file.getSize()
        );

        try {
            String objectName = saveFile(file, allowedExtensions, maxSize);
            return Result.success(buildFileUrl(objectName));
        } catch (IllegalArgumentException ex) {
            return Result.error(ex.getMessage());
        } catch (IOException ex) {
            log.error("file upload failed", ex);
            return Result.error(MessageConstant.UPLOAD_FAILED);
        }
    }

    private String saveFile(MultipartFile file, Set<String> allowedExtensions, Long maxSize) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        String normalizedFileName = normalizeFileName(file.getOriginalFilename());
        String extension = extractExtension(normalizedFileName);
        if (!allowedExtensions.contains(extension)) {
            throw new IllegalArgumentException("Unsupported file type");
        }
        if (maxSize != null && file.getSize() > maxSize) {
            throw new IllegalArgumentException("File size exceeds the configured limit");
        }

        Path uploadDir = resolveUploadDirectory();
        Files.createDirectories(uploadDir);

        String objectName = UUID.randomUUID().toString().replace("-", "") + extension;
        Path destination = uploadDir.resolve(objectName).normalize();
        file.transferTo(destination.toFile());
        return objectName;
    }

    private Path resolveUploadDirectory() {
        return Paths.get(uploadPath).toAbsolutePath().normalize();
    }

    private String normalizeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            throw new IllegalArgumentException("File name must not be blank");
        }

        String cleaned = StringUtils.cleanPath(fileName.trim());
        if (!StringUtils.hasText(cleaned)) {
            throw new IllegalArgumentException("File name must not be blank");
        }

        int separatorIndex = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        String normalized = separatorIndex >= 0 ? cleaned.substring(separatorIndex + 1) : cleaned;
        if (!StringUtils.hasText(normalized) || "..".equals(normalized)) {
            throw new IllegalArgumentException("Invalid file name");
        }
        return normalized;
    }

    private String extractExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex <= 0 || lastDotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException("File extension is required");
        }
        return fileName.substring(lastDotIndex).toLowerCase(Locale.ROOT);
    }

    private String buildFileUrl(String objectName) {
        String prefix = StringUtils.hasText(urlPrefix) ? urlPrefix.trim() : DEFAULT_URL_PREFIX;
        if (!prefix.endsWith("/")) {
            prefix += "/";
        }
        return prefix + objectName;
    }
}
