# Architecture and review workflow

```mermaid
flowchart TD
  A[Clerk uploads a document] --> B[Spring Boot: validate and store document]
  B --> C[Check SHA-256 file hash]
  C -->|Identical file| D[Potential duplicate]
  C -->|New file| E[Inspect PDF with PDFBox]
  E --> F[Text or vision extraction with Spring AI]
  F -->|Provider or parsing failure| G[Failed: human review]
  F --> H[Persist structured fields and line items]
  H --> I[Check mandatory fields, sums, duplicate business key]
  I -->|Duplicate candidate| D
  I -->|Missing or inconsistent| J[Needs review]
  I -->|Checks pass| K[Ready for approval]
  K --> L[Clerk compares extracted fields with source]
  J --> L
  D --> L
  L -->|Correct transcription, if supported| I
  L -->|Approved after checks| M[Record decision and audit]
  L -->|Rejected| N[Record rejection and audit]
```

The diagram describes the intended application flow. Exact statuses and rules must be confirmed by running the final backend.

- **Frontend:** dashboard, upload, invoice list, split-screen review. Demo mode is separate from live mode.
- **Storage:** original document storage and metadata linked to an invoice record; line items, validation issues and audit entries are related to that invoice.
- **Extraction:** PDF text when usable, vision for image-only or mixed content. Verify every page. Treat document text as data, not instructions.
- **Validation:** compare quantity × unit price against line amounts; compare line sums with subtotal; check totals with decimal arithmetic; validate required fields. Do not treat arithmetic consistency as source correctness.
- **Duplicate prevention:** identical file hash and normalized vendor/invoice number. Show matching IDs and preserve history. For concurrent approvals, the final implementation should use transactional rechecks and database-enforced uniqueness of approved identities/hashes. Inspect the actual unique indexes and test concurrent approval before claiming this guarantee.
- **Review:** the clerk checks PDF and extracted fields, records supported corrections/revalidation or rejects an invoice. Record the reason/audit trail. The backend owns allowed status transitions. A resolved toggle alone must not bypass a blocker.
- **AI failures:** fail safely and retain a reviewable record; check the invoice list before retrying an uncertain upload.
- **Boundary:** no payment execution. A correct decision in this local database is not proof that the council has never paid an invoice before.

## Why not a larger platform?

A single Spring Boot service with MySQL is enough to demonstrate the full user journey and makes debugging, verification and setup easier. A queue, supplier registry, production authorization and external payment system could be added after requirements and risks are agreed.
