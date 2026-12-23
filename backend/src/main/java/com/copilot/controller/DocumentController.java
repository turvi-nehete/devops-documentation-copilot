
package com.copilot.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.copilot.dto.request.DocumentRequest;
import com.copilot.dto.response.DocumentResponse;
import com.copilot.service.DocumentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    // Create document
    @PostMapping
    public DocumentResponse createDocument(
            @Valid @RequestBody DocumentRequest request) {
        return documentService.saveDocument(request);
    }

    // updating doc
    @PutMapping("/{id}")
    public DocumentResponse updateDocument(
        @PathVariable Long id,
        @Valid @RequestBody DocumentRequest request) {

    return documentService.updateDocument(id, request);
}

    // Get all documents
    @GetMapping
    public List<DocumentResponse> getAllDocuments() {
        return documentService.getAllDocuments();
    }

    // Get document by ID
    @GetMapping("/{id}")
    public DocumentResponse getDocumentById(@PathVariable Long id) {
        return documentService.getDocumentById(id);
    }

    // Delete document
    @DeleteMapping("/{id}")
    public void deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
    }

    @GetMapping("/page")
    public Page<DocumentResponse> getDocumentsPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String direction) {

    return documentService.getDocumentsPaginated(
            page, size, sortBy, direction
    );
}
   @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentResponse uploadDocument(
        @RequestParam("file") MultipartFile file) {

    return documentService.uploadDocument(file);
}
}
