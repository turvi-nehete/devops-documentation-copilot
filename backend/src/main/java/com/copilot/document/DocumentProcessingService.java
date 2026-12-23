package com.copilot.document;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.copilot.entity.Document;
import com.copilot.entity.DocumentChunk;
import com.copilot.rag.VectorStorageService;
import com.copilot.repository.DocumentChunkRepository;

// This service connects the three components we created: extraction → cleaning → chunking.
//  It then saves all generated chunks in PostgreSQL.
@Service
public class DocumentProcessingService {

    private final DocumentTextExtractor textExtractor;
    private final DocumentTextCleaner textCleaner;
    private final DocumentChunker documentChunker;
    private final DocumentChunkRepository chunkRepository;
    private final VectorStorageService vectorStorageService;

    public DocumentProcessingService(
            DocumentTextExtractor textExtractor,
            DocumentTextCleaner textCleaner,
            DocumentChunker documentChunker,
            DocumentChunkRepository chunkRepository,
            VectorStorageService vectorStorageService) {

        this.textExtractor = textExtractor;
        this.textCleaner = textCleaner;
        this.documentChunker = documentChunker;
        this.chunkRepository = chunkRepository;
        this.vectorStorageService = vectorStorageService;
    }

    @Transactional
    public void processDocument(Document document) throws IOException {

        // 1. Extract text
        String extractedText = textExtractor.extractText(
                document.getStoragePath(),
                document.getFileType()
        );

        // 2. Clean text
        String cleanedText = textCleaner.clean(extractedText);

        if (cleanedText.isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in the document"
            );
        }

        // 3. Split text into chunks
        List<String> chunks = documentChunker.chunkText(cleanedText);

        // 4. Prepare database records
        List<DocumentChunk> chunkEntities = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setChunkIndex(i);
            chunk.setContent(chunks.get(i));
            chunk.setDocument(document);

            chunkEntities.add(chunk);
        }

        // 5. Save chunks in PostgreSQL
        List<DocumentChunk> savedChunks =
                chunkRepository.saveAll(chunkEntities);

        // 6. Generate and store embeddings
        for (DocumentChunk chunk : savedChunks) {
            vectorStorageService.storeChunk(chunk);
        }
    }
}
