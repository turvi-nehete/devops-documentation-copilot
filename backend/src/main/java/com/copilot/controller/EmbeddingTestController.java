package com.copilot.controller;

import com.copilot.rag.EmbeddingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class EmbeddingTestController {

    private final EmbeddingService embeddingService;

    public EmbeddingTestController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @GetMapping("/embedding")
    public float[] testEmbedding(@RequestParam String text) {
        return embeddingService.generateEmbedding(text);
    }
}