package com.lab.booking.service.impl;

import com.lab.booking.common.BizException;
import com.lab.booking.common.ErrorCode;
import com.lab.booking.service.FileStorageService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private static final Set<String> ALLOW_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif", ".bmp");

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "请选择要上传的图片");
        }
        validateImage(file);
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            String ext = resolveExtension(file);
            String fileName = UUID.randomUUID() + ext;
            Path target = dir.resolve(fileName);
            try (InputStream stream = file.getInputStream()) {
                Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new BizException(ErrorCode.SYSTEM_ERROR, "文件上传失败，请稍后重试");
        }
    }

    private void validateImage(MultipartFile file) {
        String contentType = file.getContentType();
        String ext = resolveExtension(file);
        boolean extAllowed = ALLOW_EXTENSIONS.contains(ext);
        boolean contentTypeAllowed = contentType != null && contentType.startsWith("image/");
        if (!extAllowed || !contentTypeAllowed) {
            throw new BizException(ErrorCode.PARAM_INVALID, "仅支持上传 JPG/PNG/WEBP/GIF/BMP 图片");
        }
    }

    private String resolveExtension(MultipartFile file) {
        String origin = file.getOriginalFilename();
        if (origin == null || !origin.contains(".")) {
            return ".jpg";
        }
        String ext = origin.substring(origin.lastIndexOf(".")).toLowerCase();
        if (!ALLOW_EXTENSIONS.contains(ext)) {
            return ".jpg";
        }
        return ext;
    }
}
