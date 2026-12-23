
package com.copilot.rag;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.EmbeddedDocument;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.copilot.entity.DocumentChunk;

@Service
public class VectorStorageService {

    private final VectorStore vectorStore;
    private final EmbeddingService embeddingService;

    public VectorStorageService(VectorStore vectorStore, EmbeddingService embeddingService) {
        this.vectorStore = vectorStore;
        this.embeddingService = embeddingService;
    }

    public void storeChunk(DocumentChunk chunk) {

        // 1. Generate embedding using our existing service
        float[] embedding =embeddingService.generateEmbedding(chunk.getContent());

        // 2. Create a stable vector-store ID
        String vectorId = UUID.nameUUIDFromBytes(("chunk-" + chunk.getId())
                          .getBytes(StandardCharsets.UTF_8)
                          ).toString();

        // 3. Attach metadata
        Map<String, Object> metadata = Map.of(
                "chunkId", chunk.getId(),
                "documentId", chunk.getDocument().getId(),
                "chunkIndex", chunk.getChunkIndex(),
                "filename", chunk.getDocument().getFilename()
        );

        // 4. Create Spring AI Document
        Document vectorDocument = new Document(
                vectorId,
                chunk.getContent(),
                metadata
        );

        // 5. Store pre-generated embedding in pgvector
        EmbeddedDocument embeddedDocument = new EmbeddedDocument(vectorDocument, embedding);
        vectorStore.upsert(List.of(embeddedDocument));
    }
}
