
package com.copilot.dto.response;

public class DocumentResponse {

    private Long id;
    private String filename;
    private String fileType;

    public DocumentResponse() {
    }

    public DocumentResponse(Long id, String filename, String fileType) {
        this.id = id;
        this.filename = filename;
        this.fileType = fileType;
    }

    public Long getId() {
        return id;
    }

    public String getFilename() {
        return filename;
    }

    public String getFileType() {
        return fileType;
    }
}
