package com.patientmanagement.document_service.controller;

import com.patientmanagement.document_service.model.DocumentResponse;
import com.patientmanagement.document_service.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/patients")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService)
    {
        this.documentService = documentService;
    }
    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> homeRoute()
    {
        Map<String, Object> bodyData = new HashMap<>();
        bodyData.put("status", "success");
        bodyData.put("message", "Welcome to the home route updated!");
        bodyData.put("version", "1.0.0");

        // 2. Return it with a 200 OK status
        return ResponseEntity.ok(bodyData);
    }


    // POST /patients/{patientId}/documents
    @PostMapping("/{patientId}/documents")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @PathVariable String patientId,
            @RequestParam("file") MultipartFile file) {

        try {
            log.info("Upload request received for patient: {}", patientId);
            DocumentResponse response = documentService.uploadDocument(patientId, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IOException e) {
            log.error("Upload failed for patient: {}", patientId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET /patients/{patientId}/documents
    @GetMapping("/{patientId}/documents")
    public ResponseEntity<List<DocumentResponse>> getDocuments(
            @PathVariable String patientId) {

        log.info("Fetch documents request for patient: {}", patientId);
        List<DocumentResponse> documents = documentService.getDocuments(patientId);
        return ResponseEntity.ok(documents);
    }

    @DeleteMapping("/{patientId}/documents/{fileName}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable String patientId,
            @PathVariable String fileName) {

        documentService.deleteDocument(patientId, fileName);
        return ResponseEntity.noContent().build();
    }
}
