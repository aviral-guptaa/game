package com.game.service;

import com.game.config.AppProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class MediaStorageService {

    private final Path storagePath;

    public MediaStorageService(AppProperties properties) throws IOException {
        this.storagePath = Path.of(properties.media().storagePath()).toAbsolutePath().normalize();
        Files.createDirectories(this.storagePath);
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "media" : file.getOriginalFilename());
        String filename = UUID.randomUUID() + "-" + original;
        Path target = storagePath.resolve(filename);
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to store media file", exception);
        }
        return target.toString();
    }
}
