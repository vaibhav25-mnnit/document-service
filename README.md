# Document Service

Microservice for uploading and retrieving patient documents using AWS S3.

## Features
- Upload documents to S3 with validation (file type, size limits)
- Retrieve all documents for a patient with secure presigned URLs
- Delete documents
- Centralized error handling

## Tech Stack
- Java 21, Spring Boot 3.2.5
- AWS SDK v2 (S3)
- Maven

## Endpoints
- `POST /patients/{patientId}/documents` — upload a document
- `GET /patients/{patientId}/documents` — list all documents (returns presigned URLs)
- `DELETE /patients/{patientId}/documents/{fileName}` — delete a document

## Security Notes
- Presigned URLs expire after 1 hour
- S3 bucket has all public access blocked
- Credentials are never hardcoded; loaded via environment variables