package com.library.service;

import com.library.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class StorageService {

    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    public StoredFile storeImage(MultipartFile file, String bookId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择图片");
        }
        if (file.getSize() > 10 * 1024 * 1024L) {
            throw new BusinessException("图片不能超过 10MB");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException("只支持 jpg/png/gif/webp 图片");
        }
        String original = file.getOriginalFilename() == null ? "image" : file.getOriginalFilename();
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!EXTENSIONS.contains(ext)) {
            throw new BusinessException("图片扩展名不合法");
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path root = Path.of(uploadDir).toAbsolutePath().normalize();
        Path target = root.resolve("books").resolve(bookId).resolve(fileName).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessException("非法的文件路径");
        }
        try {
            Files.createDirectories(target.getParent());
            try (var in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new BusinessException("图片保存失败");
        }
        return new StoredFile(fileName, "/uploads/books/" + bookId + "/" + fileName);
    }

    public void deleteQuietly(String url) {
        if (url == null || !url.startsWith("/uploads/")) {
            return;
        }
        Path root = Path.of(uploadDir).toAbsolutePath().normalize();
        Path target = root.resolve(url.substring("/uploads/".length())).normalize();
        if (!target.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
        }
    }

    public record StoredFile(String fileName, String url) {
    }
}
