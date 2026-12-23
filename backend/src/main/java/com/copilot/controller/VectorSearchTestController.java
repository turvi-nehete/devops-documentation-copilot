
package com.copilot.controller;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.copilot.rag.VectorSearchService;

@RestController
@RequestMapping("/api/test")
public class VectorSearchTestController {

    private final VectorSearchService vectorSearchService;

    public VectorSearchTestController(
            VectorSearchService vectorSearchService) {
        this.vectorSearchService = vectorSearchService;
    }

    @GetMapping("/search")
    public List<Document> search(
            @RequestParam String question) {

        return vectorSearchService.searchSimilarChunks(question);
    }
}
