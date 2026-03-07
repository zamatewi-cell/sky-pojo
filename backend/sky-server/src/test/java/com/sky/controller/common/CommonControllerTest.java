package com.sky.controller.common;

import com.sky.handler.GlobalExceptionHandler;
import com.sky.result.Result;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommonControllerTest {

    private MockMvc mockMvc;
    private CommonController controller;
    private Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        controller = new CommonController();
        tempDir = Files.createTempDirectory("common-controller-test");
        ReflectionTestUtils.setField(controller, "uploadPath", tempDir.toString() + "\\");
        ReflectionTestUtils.setField(controller, "urlPrefix", "https://cdn.example/");

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (Exception ignored) {
                        }
                    });
        }
    }

    @Test
    void uploadShouldPersistFileAndReturnUrl() throws Exception {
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
    void uploadShouldCreateMissingDirectoryBeforeSavingFile() throws Exception {
        Path nestedDir = tempDir.resolve("nested").resolve("uploads");
        ReflectionTestUtils.setField(controller, "uploadPath", nestedDir.toString() + "\\");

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

        assertEquals(1L, Files.list(nestedDir).count());
    }

    @Test
    void uploadImageShouldRejectUnsupportedExtension() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "bad.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "bad".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/common/upload/image").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void uploadImageShouldRejectOversizedFile() throws Exception {
        byte[] content = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.png",
                MediaType.IMAGE_PNG_VALUE,
                content
        );

        mockMvc.perform(multipart("/common/upload/image").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void uploadImageShouldAcceptSupportedImage() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "avatar.png",
                MediaType.IMAGE_PNG_VALUE,
                "png-data".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/common/upload/image").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(startsWith("https://cdn.example/")));

        assertEquals(1L, Files.list(tempDir).count());
    }

    @Test
    void uploadShouldReturnErrorWhenTransferFails() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("broken.txt");
        doThrow(new IOException("disk full")).when(file).transferTo(any(File.class));

        Result<String> result = controller.upload(file);

        assertEquals(500, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void downloadShouldStreamExistingFile() throws Exception {
        Files.writeString(tempDir.resolve("demo.txt"), "download-data", StandardCharsets.UTF_8);

        mockMvc.perform(get("/common/download").param("name", "demo.txt"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=demo.txt"))
                .andExpect(content().bytes("download-data".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void downloadShouldSwallowMissingFileErrors() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.download("missing.txt", response);

        assertArrayEquals(new byte[0], response.getContentAsByteArray());
        assertNull(response.getHeader("Content-Disposition"));
    }
}
