package com.patientmanagement.document_service.service;


import com.patientmanagement.document_service.controller.DocumentController;
import com.patientmanagement.document_service.model.DocumentResponse;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

import javax.print.Doc;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import java.time.Duration;

@Service
public class DocumentService {

    private final S3Client s3Client;
    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    public DocumentService(S3Client s3Client)
    {
        this.s3Client = s3Client;
    }

    @Value("${aws.s3.bucketName}")
    private String bucketName;

    @Value("${aws.region}")
    private String region;

    @Value("${aws.accessKey}")
    private String accessKey;

    @Value("${aws.secretKey}")
    private String secretKey;

    public DocumentResponse uploadDocument(String patientId, MultipartFile file) throws IOException
    {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds 10MB limit");
        }

        List<String> allowedTypes = List.of("application/pdf", "image/jpeg", "image/png");
        if (!allowedTypes.contains(file.getContentType())) {
            throw new IllegalArgumentException("File type not allowed. Only PDF, JPEG, PNG permitted");
        }

        // Structure: patients/P001/report.pdf
        String key = "patients/" + patientId + "/" + file.getOriginalFilename();

        log.info("Uploading file: {} for patient: {}", file.getOriginalFilename(), patientId);

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );

        // Build the S3 URL
        String fileUrl = generatePresignedUrl(key);

        log.info("File uploaded successfully: {}", fileUrl);

        return new DocumentResponse(
                file.getOriginalFilename(),
                patientId,
                fileUrl,
                Instant.now().toString(),
                file.getSize()
        );

    }

    // Get all documents for a patient
    public List<DocumentResponse> getDocuments(String patientId) {

        // Prefix filters only files for this patient
        String prefix = "patients/" + patientId + "/";

        log.info("Fetching documents for patient: {}", patientId);

        // List all objects in S3 with this prefix
        ListObjectsV2Response response = s3Client.listObjectsV2(
                ListObjectsV2Request.builder()
                        .bucket(bucketName)
                        .prefix(prefix)
                        .build()
        );

        // Convert S3 objects to our response model
        return response.contents().stream()
                .map(s3Object -> mapToDocumentResponse(s3Object, patientId))
                .collect(Collectors.toList());
    }

    // Helper method to convert S3Object to DocumentResponse
    private DocumentResponse mapToDocumentResponse(S3Object s3Object, String patientId) {

        String fileName = s3Object.key().replace("patients/" + patientId + "/", "");
        String fileUrl = generatePresignedUrl(s3Object.key());

        return new DocumentResponse(
                fileName,
                patientId,
                fileUrl,
                s3Object.lastModified().toString(),
                s3Object.size()
        );
    }

    private String generatePresignedUrl(String key) {

        S3Presigner presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .build();

        PresignedGetObjectRequest presignedRequest = presigner.presignGetObject(r -> r
                .signatureDuration(Duration.ofHours(1))
                .getObjectRequest(g -> g
                        .bucket(bucketName)
                        .key(key))
        );

        presigner.close();

        return presignedRequest.url().toString();
    }

    public void deleteDocument(String patientId, String fileName) {
        String key = "patients/" + patientId + "/" + fileName;

        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build());
    }
}
