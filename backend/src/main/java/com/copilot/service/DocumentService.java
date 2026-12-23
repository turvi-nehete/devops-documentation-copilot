
package com.copilot.service;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.copilot.document.DocumentProcessingService;
import com.copilot.document.DocumentStorageService;
import com.copilot.dto.request.DocumentRequest;
import com.copilot.dto.response.DocumentResponse;
import com.copilot.entity.Document;
import com.copilot.exception.ResourceNotFoundException;
import com.copilot.repository.DocumentRepository;
@Service
public class DocumentService {

    private static final Logger logger =
        LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final DocumentStorageService documentStorageService;
    private final DocumentProcessingService documentProcessingService;


    public DocumentService(
        DocumentRepository documentRepository,
        DocumentStorageService documentStorageService,
        DocumentProcessingService documentProcessingService) {

    this.documentRepository = documentRepository;
    this.documentStorageService = documentStorageService;
    this.documentProcessingService = documentProcessingService;
}

    // Create document
    @Transactional
    public DocumentResponse saveDocument(DocumentRequest request) {

        Document document = new Document();

        document.setFilename(request.getFilename());
        document.setFileType(request.getFileType());

        Document savedDocument = documentRepository.save(document);

        logger.info("Saving document: {}", request.getFilename());

        return new DocumentResponse(
                savedDocument.getId(),
                savedDocument.getFilename(),
                savedDocument.getFileType()
        );
    }

    //updating doc
    @Transactional
    public DocumentResponse updateDocument(Long id, DocumentRequest request) {

    Document document = documentRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Document not found with ID: " + id
                    )
            );

    document.setFilename(request.getFilename());
    document.setFileType(request.getFileType());

    Document updatedDocument = documentRepository.save(document);

    return new DocumentResponse(
            updatedDocument.getId(),
            updatedDocument.getFilename(),
            updatedDocument.getFileType()
    );
}

    // Get all documents
    @Transactional(readOnly = true)
    public List<DocumentResponse> getAllDocuments() {

        return documentRepository.findAll()
                .stream()
                .map(document -> new DocumentResponse(
                        document.getId(),
                        document.getFilename(),
                        document.getFileType()
                ))
                .toList();
    }

    // Get document by ID
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Document not found with ID: " + id
                        )
                );

        return new DocumentResponse(
                document.getId(),
                document.getFilename(),
                document.getFileType()
        );
    }

    // Delete document
    @Transactional
    public void deleteDocument(Long id) {
        documentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> getDocumentsPaginated(
        int page, int size, String sortBy, String direction) {

     Sort sort = direction.equalsIgnoreCase("desc")
            ? Sort.by(sortBy).descending()
            : Sort.by(sortBy).ascending();

     Pageable pageable = PageRequest.of(page, size, sort);

    return documentRepository.findAll(pageable)
            .map(document -> new DocumentResponse(
                    document.getId(),
                    document.getFilename(),
                    document.getFileType()
            ));
}
    @Transactional
public DocumentResponse uploadDocument(MultipartFile file) {

    if (file.isEmpty()) {
        throw new IllegalArgumentException("Uploaded file is empty");
    }

    try {
        // 1. Store the actual file
        String storagePath = documentStorageService.store(file);

        String filename = file.getOriginalFilename();
        String fileType = filename.substring(
                filename.lastIndexOf('.') + 1
        ).toUpperCase();

        // 2. Save document metadata
        Document document = new Document();
        document.setFilename(filename);
        document.setFileType(fileType);
        document.setStoragePath(storagePath);

        Document savedDocument = documentRepository.save(document);

        // 3. Extract, clean, chunk and save text
        documentProcessingService.processDocument(savedDocument);

        return new DocumentResponse(
                savedDocument.getId(),
                savedDocument.getFilename(),
                savedDocument.getFileType()
        );

    } catch (IOException e) {
        throw new RuntimeException("Failed to process uploaded document", e);
    }
}
}
