package com.ecoquestra.media;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface StorageService {
    String store(MultipartFile file, String subdirectory) throws IOException;
}
