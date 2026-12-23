package com.copilot.document;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

@Service
public class DocumentTextExtractor {

    public String extractText(String storagePath, String fileType)
            throws IOException {

        Path filePath = Path.of(storagePath);

        if (fileType.equalsIgnoreCase("PDF")) {
            try (PDDocument document = Loader.loadPDF(filePath.toFile())) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(document);
            }
        }

        if (fileType.equalsIgnoreCase("TXT")
                || fileType.equalsIgnoreCase("MD")) {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        }

        throw new IllegalArgumentException("Unsupported file type");
    }
}