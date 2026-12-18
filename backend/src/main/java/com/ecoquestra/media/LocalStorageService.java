package com.ecoquestra.media;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {
    private final Path root;
    private final String publicBaseUrl;

    public LocalStorageService(@Value("${storage.path:./data/uploads}") String storagePath,
                               @Value("${storage.public-base-url:/uploads}") String publicBaseUrl) {
        this.root = Path.of(storagePath).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl;
    }

    @Override
    public String store(MultipartFile file, String subdirectory) throws IOException {
        Path directory = root.resolve(subdirectory).normalize();
        Files.createDirectories(directory);
        String extension = "";
        String originalName = file.getOriginalFilename();
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf('.'));
        }
        String filename = UUID.randomUUID() + extension;
        Files.copy(file.getInputStream(), directory.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        return publicBaseUrl + "/" + subdirectory + "/" + filename;
    }
}
