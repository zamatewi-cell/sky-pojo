package com.sky.controller.common;

import com.sky.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/common")
@Tag(name = "通用接口")
@Slf4j
public class CommonController {

    @Value("${sky.upload.path}")
    private String uploadPath;

    @Value("${sky.upload.url-prefix}")
    private String urlPrefix;

    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        log.info("文件上传：{}", file);

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String objectName = UUID.randomUUID().toString() + extension;

            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File destFile = new File(uploadPath + objectName);
            file.transferTo(destFile);

            String fileUrl = urlPrefix + objectName;
            return Result.success(fileUrl);
        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage());
            return Result.error("文件上传失败");
        }
    }

    @PostMapping("/upload/image")
    @Operation(summary = "图片上传")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        log.info("图片上传：{}", file);

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        
        if (!extension.matches("\\.(jpg|jpeg|png|gif|webp)$")) {
            return Result.error("只支持jpg、jpeg、png、gif、webp格式的图片");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片大小不能超过5MB");
        }

        return upload(file);
    }

    @GetMapping("/download")
    @Operation(summary = "下载文件")
    public void download(@RequestParam("name") String fileName, HttpServletResponse response) {
        log.info("下载文件：{}", fileName);

        try {
            FileInputStream fileInputStream = new FileInputStream(new File(uploadPath + fileName));

            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            int len = 0;
            byte[] bytes = new byte[1024];
            while ((len = fileInputStream.read(bytes)) != -1) {
                response.getOutputStream().write(bytes, 0, len);
                response.getOutputStream().flush();
            }

            fileInputStream.close();
            response.getOutputStream().close();
        } catch (Exception e) {
            log.error("文件下载失败：{}", e.getMessage());
        }
    }
}
