
package com.copilot.document;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentStorageService {

    @Value("${app.upload.dir:uploads}")
    private String uploadDirectory;

    public String store(MultipartFile file) throws IOException {

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("Invalid filename");
        }

        String extension = originalFilename.substring(
                originalFilename.lastIndexOf('.') + 1
        ).toLowerCase();

        if (!extension.matches("pdf|txt|md")) {
            throw new IllegalArgumentException(
                    "Only PDF, TXT and Markdown files are allowed"
            );
        }

        Path uploadPath = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(uploadPath);

        String storedFilename = UUID.randomUUID() + "." + extension;

        Path destination = uploadPath.resolve(storedFilename);

        Files.copy(file.getInputStream(), destination);

        return destination.toString();
    }
}
