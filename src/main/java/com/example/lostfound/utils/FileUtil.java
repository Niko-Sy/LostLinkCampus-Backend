package com.example.lostfound.utils;

import com.example.lostfound.exception.BusinessException;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUtil {
    private static final List<String> ALLOWED_EXT = List.of("jpg", "jpeg", "png", "webp");
    private final Path uploadDir;
    private final String urlPrefix;

    public FileUtil(@Value("${app.upload.dir}") String uploadDir, @Value("${app.upload.url-prefix}") String urlPrefix) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
        this.urlPrefix = urlPrefix;
    }

    public String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new BusinessException("上传文件不能为空");
        String original = file.getOriginalFilename();
        String ext = original == null || !original.contains(".") ? ""
                : original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        if (!ALLOWED_EXT.contains(ext))
            throw new BusinessException("仅支持 jpg、jpeg、png、webp 图片");
        String day = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String filename = UUID.randomUUID() + "." + ext;
        Path target = uploadDir.resolve(day).resolve(filename).normalize();
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败");
        }
        return urlPrefix + "/" + day + "/" + filename;
    }

    public Path getUploadDir() {
        return uploadDir;
    }
}
