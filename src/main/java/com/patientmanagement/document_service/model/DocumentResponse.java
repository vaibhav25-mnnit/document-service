package com.patientmanagement.document_service.model;

public class DocumentResponse {

    private String fileName;
    private String patientId;
    private String fileUrl;
    private String uploadedAt;
    private long fileSizeBytes;

    // Empty constructor
    public DocumentResponse() {}

    // All args constructor
    public DocumentResponse(String fileName, String patientId, String fileUrl, String uploadedAt, long fileSizeBytes) {
        this.fileName = fileName;
        this.patientId = patientId;
        this.fileUrl = fileUrl;
        this.uploadedAt = uploadedAt;
        this.fileSizeBytes = fileSizeBytes;
    }

    // Getters
    public String getFileName() { return fileName; }
    public String getPatientId() { return patientId; }
    public String getFileUrl() { return fileUrl; }
    public String getUploadedAt() { return uploadedAt; }
    public long getFileSizeBytes() { return fileSizeBytes; }

    // Setters
    public void setFileName(String fileName) { this.fileName = fileName; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public void setUploadedAt(String uploadedAt) { this.uploadedAt = uploadedAt; }
    public void setFileSizeBytes(long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }
}