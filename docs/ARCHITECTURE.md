## Phase 2 — Database Design

The application uses a relational database with four primary entities: `Invoice`, `InvoiceLineItem`, `ValidationIssue`, and `AuditLog`.

### Design decisions

- `BigDecimal` is used for financial values to avoid floating-point precision errors.
- SHA-256 file hashes support exact-file duplicate detection.
- Normalized vendor names and invoice numbers support business-level duplicate detection.
- Duplicate submissions are retained for investigation.
- Validation issues are stored separately to provide transparent explanations to clerks.
- Audit records capture system actions, human corrections, and approval decisions.
- Optimistic locking helps prevent conflicting updates by multiple clerks.
- JPA entities are not directly exposed through REST APIs.

### Limitations

- Vendor names are not authoritative supplier identifiers.
- Duplicate detection is limited to records available within the application.
- Database indexes alone do not prevent concurrent duplicate approvals.
- Audit records are not yet protected by production-grade tamper-resistant storage.
- Database schema generation uses Hibernate `ddl-auto=update` during development.

### AI assistance

ChatGPT was used to assist  in test preparation. The generated code must be reviewed and validated through local execution before being considered correct.

## Phase 3 — Invoice Upload and File Management

### Implementation

- Multipart invoice upload through a REST API.
- File size, filename, extension, and signature validation.
- UUID-based file storage outside public application resources.
- SHA-256 hashing for exact-file duplicate detection.
- Duplicate submissions retained and flagged for human review.
- Transactional persistence of invoice metadata, validation issues, and audit events.
- Compensating filesystem cleanup when database persistence fails.
- Centralized exception handling.

### Engineering trade-offs and limitations

- Local filesystem storage was selected to reduce infrastructure complexity.
- Files are read into memory because the MVP enforces a 10 MB upload limit.
- File signatures identify likely document formats but do not guarantee document integrity or safety.
- SHA-256 detects identical files, not modified or rescanned invoices.
- Concurrent duplicate uploads may not be detected immediately.
- Filesystem and database operations are not fully atomic.
- Authentication and production-grade document access controls are not yet implemented.

### AI assistance

ChatGPT assisted with  Java code generation, and test preparation. Correctness must be established through local test execution, manual verification, and review of actual results.