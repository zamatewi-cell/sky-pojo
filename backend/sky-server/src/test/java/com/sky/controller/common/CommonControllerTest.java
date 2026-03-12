package com.sky.controller.common;

import com.sky.constant.MessageConstant;
import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CommonControllerTest {

    @TempDir
    Path tempDir;

    private CommonController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        controller = new CommonController();
        ReflectionTestUtils.setField(controller, "uploadPath", tempDir.toString());
        ReflectionTestUtils.setField(controller, "urlPrefix", "https://cdn.example/");
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (Files.exists(tempDir)) {
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                        }
                    });
        }
    }

    @Test
    void uploadShouldPersistFileAndReturnConfiguredUrl() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "demo.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "hello".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/common/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(startsWith("https://cdn.example/")));

        assertEquals(1L, Files.list(tempDir).count());
    }

    @Test
    void uploadShouldCreateNestedDirectoryWhenMissing() throws Exception {
        Path nestedDir = tempDir.resolve("nested").resolve("uploads");
        ReflectionTestUtils.setField(controller, "uploadPath", nestedDir.toString());

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "demo.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "hello".getBytes(StandardCharsets.UTF_8)
        );

        Result<String> result = controller.upload(file);

        assertEquals(200, result.getCode());
        assertTrue(Files.exists(nestedDir));
        assertEquals(1L, Files.list(nestedDir).count());
    }

    @Test
    void uploadShouldRejectNullAndEmptyFiles() {
        Result<String> nullResult = controller.upload(null);
        Result<String> emptyResult = controller.upload(new MockMultipartFile("file", "demo.txt", MediaType.TEXT_PLAIN_VALUE, new byte[0]));

        assertEquals(500, nullResult.getCode());
        assertEquals(500, emptyResult.getCode());
    }

    @Test
    void uploadShouldRejectBlankOrExtensionlessFileNames() {
        Result<String> blankNameResult = controller.upload(
                new MockMultipartFile("file", " ", MediaType.TEXT_PLAIN_VALUE, "data".getBytes(StandardCharsets.UTF_8))
        );
        Result<String> noExtensionResult = controller.upload(
                new MockMultipartFile("file", "demo", MediaType.TEXT_PLAIN_VALUE, "data".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(500, blankNameResult.getCode());
        assertEquals(500, noExtensionResult.getCode());
    }

    @Test
    void uploadShouldRejectUnsupportedExtension() {
        Result<String> result = controller.upload(
                new MockMultipartFile("file", "evil.exe", MediaType.APPLICATION_OCTET_STREAM_VALUE, "bad".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(500, result.getCode());
        assertEquals("Unsupported file type", result.getMessage());
    }

    @Test
    void uploadShouldNormalizeClientSidePathPrefixBeforeSaving() throws Exception {
        Result<String> result = controller.upload(
                new MockMultipartFile("file", "C:\\fakepath\\avatar.png", MediaType.IMAGE_PNG_VALUE, "png".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(200, result.getCode());
        List<Path> files = Files.list(tempDir).toList();
        assertEquals(1, files.size());
        assertTrue(files.get(0).getFileName().toString().endsWith(".png"));
    }

    @Test
    void uploadShouldAppendTrailingSlashWhenConfiguredPrefixMissingSlash() {
        ReflectionTestUtils.setField(controller, "urlPrefix", "https://cdn.example");

        Result<String> result = controller.upload(
                new MockMultipartFile("file", "demo.txt", MediaType.TEXT_PLAIN_VALUE, "ok".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(200, result.getCode());
        assertTrue(result.getData().startsWith("https://cdn.example/"));
    }

    @Test
    void uploadShouldFallbackToDefaultPrefixWhenConfiguredPrefixIsBlank() {
        ReflectionTestUtils.setField(controller, "urlPrefix", " ");

        Result<String> result = controller.upload(
                new MockMultipartFile("file", "demo.txt", MediaType.TEXT_PLAIN_VALUE, "ok".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(200, result.getCode());
        assertTrue(result.getData().startsWith("/upload/"));
    }

    @Test
    void uploadImageShouldRejectUnsupportedExtensionAndOversizedPayload() {
        Result<String> badTypeResult = controller.uploadImage(
                new MockMultipartFile("file", "bad.txt", MediaType.TEXT_PLAIN_VALUE, "bad".getBytes(StandardCharsets.UTF_8))
        );
        Result<String> oversizedResult = controller.uploadImage(
                new MockMultipartFile("file", "large.png", MediaType.IMAGE_PNG_VALUE, new byte[5 * 1024 * 1024 + 1])
        );

        assertEquals(500, badTypeResult.getCode());
        assertEquals(500, oversizedResult.getCode());
    }

    @Test
    void uploadImageShouldAcceptSupportedImage() {
        Result<String> result = controller.uploadImage(
                new MockMultipartFile("file", "avatar.webp", "image/webp", "webp".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(200, result.getCode());
        assertTrue(result.getData().startsWith("https://cdn.example/"));
    }

    @Test
    void uploadShouldReturnConfiguredUploadFailureWhenTransferFails() throws Exception {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(file.getOriginalFilename()).thenReturn("broken.txt");
        Mockito.when(file.getSize()).thenReturn(2L);
        Mockito.when(file.isEmpty()).thenReturn(false);
        Mockito.doThrow(new IOException("disk full")).when(file).transferTo(Mockito.any(File.class));

        Result<String> result = controller.upload(file);

        assertEquals(500, result.getCode());
        assertEquals(MessageConstant.UPLOAD_FAILED, result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void downloadShouldStreamExistingFile() throws Exception {
        Files.writeString(tempDir.resolve("demo.txt"), "download-data", StandardCharsets.UTF_8);

        mockMvc.perform(get("/common/download").param("name", "demo.txt"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("demo.txt")))
                .andExpect(content().bytes("download-data".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void downloadShouldAllowNormalizedRelativeClientPathButStayInsideUploadDir() throws Exception {
        Files.writeString(tempDir.resolve("demo.txt"), "download-data", StandardCharsets.UTF_8);

        mockMvc.perform(get("/common/download").param("name", "../demo.txt"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("download-data".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void downloadShouldUseOctetStreamWhenProbeContentTypeReturnsNull() throws Exception {
        Files.write(tempDir.resolve("demo.unknown"), new byte[]{1, 2, 3});
        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.download("demo.unknown", response);

        assertEquals(MediaType.APPLICATION_OCTET_STREAM_VALUE, response.getContentType());
        assertArrayEquals(new byte[]{1, 2, 3}, response.getContentAsByteArray());
    }

    @Test
    void downloadShouldReturnNotFoundWhenFileMissing() throws Exception {
        mockMvc.perform(get("/common/download").param("name", "missing.txt"))
                .andExpect(status().isNotFound());
    }

    @Test
    void downloadShouldReturnNotFoundWhenResolvedTargetIsDirectory() throws Exception {
        Files.createDirectories(tempDir.resolve("folder.txt"));

        mockMvc.perform(get("/common/download").param("name", "folder.txt"))
                .andExpect(status().isNotFound());
    }

    @Test
    void downloadShouldReturnBadRequestWhenNameBlankOrInvalid() throws Exception {
        mockMvc.perform(get("/common/download").param("name", " "))
                .andExpect(status().isBadRequest());

        MockHttpServletResponse response = new MockHttpServletResponse();
        controller.download(".", response);

        assertEquals(400, response.getStatus());
        assertNotNull(response.getErrorMessage());
    }

    @Test
    void downloadShouldReturnBadRequestWhenNameIsParentTraversalMarker() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.download("..", response);

        assertEquals(400, response.getStatus());
        assertNotNull(response.getErrorMessage());
    }

    @Test
    void uploadShouldRejectFileNameEndingWithDot() {
        Result<String> result = controller.upload(
                new MockMultipartFile("file", "demo.", MediaType.TEXT_PLAIN_VALUE, "data".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(500, result.getCode());
        assertEquals("File extension is required", result.getMessage());
    }

    @Test
    void uploadShouldRejectFileNameResolvedToBlankAfterNormalization() {
        Result<String> result = controller.upload(
                new MockMultipartFile("file", "/", MediaType.TEXT_PLAIN_VALUE, "data".getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(500, result.getCode());
        assertEquals("Invalid file name", result.getMessage());
    }
}
