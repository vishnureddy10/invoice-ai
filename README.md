# InvoiceAia — AI invoice processing & duplicate detection

A human-in-the-loop invoice review tool for a city council's accounts team. Staff upload invoices, inspect AI-extracted header fields and line items alongside the original document, and review validation issues before recording an approval decision. The goal is to reduce retyping and help prevent duplicate payments, not to trust AI blindly.

## Problem and approach

- Read digital PDFs and scanned invoices.
- Extract vendor, invoice number, dates, currency, line items and financial totals using Spring AI.
- Check mandatory fields, arithmetic and duplicate candidates independently of the model.
- Show the original document, extracted values, validation issues and audit history.
- Keep the clerk responsible for the final decision. An approved record is a workflow decision, **not an executed payment**.

This is a local MVP. The council's payment system, authoritative supplier records and historical payment data are not integrated.

## Review states

| State | Meaning |
| --- | --- |
| UPLOADED / PROCESSING | Document received / processing in progress |
| EXTRACTED | AI returned structured invoice fields; this does not prove they are correct |
| READY_FOR_APPROVAL | Automated checks passed; compare the fields with the original first |
| NEEDS_REVIEW | Missing, inconsistent or suspicious data requires human inspection |
| POTENTIAL_DUPLICATE | Existing invoice match; investigate before proceeding |
| FAILED | Processing did not complete; no approval on the basis of failed extraction |
| APPROVED / REJECTED | Clerk's recorded review decision |

Status names should match the final backend enum. A validation check can find discrepancies but cannot prove the AI has read every source value correctly.

## Technology

| Layer | Technology |
| --- | --- |
| Frontend | React, Vite, React Router, Axios |
| Backend | Java, Spring Boot, Spring Data JPA |
| AI | Spring AI, Gemini via the OpenAI-compatible API |
| Documents | Apache PDFBox; vision-capable extraction for image-based content |
| Database | MySQL |
| Verification | Existing automated tests, source-grounded invoice test cases and human review |

## Getting started

Expected repository layout (adapt the folder names to your own project):

```text
invoiceaia/
  backend/                  # Spring Boot project, pom.xml, src/
  frontend/                 # React application, package.json, src/
  docs/
    QUESTIONS_AND_ASSUMPTIONS.md
    ARCHITECTURE.md
    VERIFICATION_LOG.md
  test-invoices/
    README.md
    GROUND_TRUTH.json
    T01-...pdf through T09-...pdf
  README.md
  .gitignore
```

### 1. Backend

Install the JDK required by the backend pom.xml, MySQL, and Maven (or use the project's Maven wrapper). Create a local database matching your existing JDBC configuration:

```sql
CREATE DATABASE IF NOT EXISTS invoiceguard_db;
```

Configure the JDBC URL/user, database password, upload directory and Gemini API credentials in the backend. Prefer environment variables or an ignored local configuration file. For example, if your application.properties uses these placeholders:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/invoiceguard_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.ai.openai.api-key=${GEMINI_API_KEY}
spring.ai.openai.base-url=https://generativelanguage.googleapis.com/v1beta/openai/
spring.ai.openai.chat.options.model=${GEMINI_MODEL}
```

Use the model identifier that you have actually confirmed works with your Gemini account and that supports your document extraction needs. Availability and quotas can change; do not commit API keys. Match these examples to the Spring AI provider and version already used in your code.

Run Spring Boot from your IDE (e.g. STS) or from Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

If there is no wrapper, use `mvn spring-boot:run`. The backend should be reachable on http://localhost:8080.

### 2. Frontend

Use Node.js compatible with your project's Vite version (Node 22 LTS is recommended for the supplied frontend). From Windows CMD:

```cmd
cd frontend
npm ci
copy .env.example .env
```

If your frontend does not have a package lockfile, use `npm install`. Set `frontend/.env` to:

```dotenv
VITE_API_MODE=live
VITE_API_BASE_URL=/api
```

Run `npm run dev` and open http://localhost:5173. The supplied Vite development proxy forwards /api requests to port 8080. Restart Vite after changing environment variables. `VITE_API_MODE=demo` is explicitly simulated and must not be used for real extraction verification.

### 3. Review an invoice

Upload a synthetic PDF. Wait for the extraction response, open its detail page, compare the source image/PDF against every extracted field, inspect duplicate matches, validation issues and audit history, and record a decision only when the evidence supports it. Correct only transcription errors with source evidence; do not change an incorrect supplier claim to force arithmetic to pass.

## API contract

The frontend uses these routes; verify against the actual controller mappings in your backend.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | /api/invoices/upload | Multipart document upload (field: file) |
| GET | /api/invoices | List invoice summaries |
| GET | /api/invoices/{id} | Extracted invoice details |
| GET | /api/invoices/{id}/file | Original uploaded document |
| PATCH | /api/invoices/{id}/issues/{issueId} | Review an issue, subject to backend checks |

Document the actual correction, approval and rejection routes from your final controller if implemented. All final review decisions and revalidation must be enforced by the backend, not only the UI. See [architecture](docs/ARCHITECTURE.md).

## Verification

- [Questions & assumptions](docs/QUESTIONS_AND_ASSUMPTIONS.md)
- [Verification log](docs/VERIFICATION_LOG.md)
- [Test fixture instructions](test-invoices/README.md)
- [Expected values](test-invoices/GROUND_TRUTH.json)

From the backend project run `mvnw.cmd test` (Windows) or `./mvnw test` (Unix); configure any required test database and variables. From the frontend run `npm test` and `npm run build` if those scripts are present. Record actual pass/fail results. The synthetic invoice tests exercise the entire application with the real model, and require a separate comparison against the source PDF.

The supplied test documents are synthetic; their source data and file properties were checked. Final end-to-end results are pending until the application is executed locally. See the verification log for actual observations, not model-generated claims.

Add screenshots from the live application after verification: dashboard, successful source comparison, potential duplicate, validation discrepancy, and recorded review decision.

## Decisions and limitations

- A modular monolith and synchronous processing keep the prototype small; no queues or additional services are required.
- Hash matching catches identical files; normalized vendor + invoice number matching can catch reformatted copies. It cannot discover every possible repeat payment or reliably resolve supplier aliases.
- Monetary checks use decimal arithmetic and an explicitly chosen rounding tolerance. Such checks cannot detect all internally consistent but incorrectly extracted values.
- Uncertain scans, unreadable fields and provider failures must be shown for review; extraction is not guaranteed.
- Approval checks and uniqueness constraints must be verified in the final database; no payment is initiated.
- A demonstration clerk identity is not production authentication. Access control, retention, supplier reconciliation, privacy approval for external AI processing and payment integrations are future production requirements.
- The document is untrusted input. Extraction instructions must not let document text authorize actions or change validation rules. The adversarial fixture is a targeted test, not proof of security.

## How AI was used

Spring AI sends document content to a language/vision model to extract structured fields. Deterministic Java checks and clerk review are intended to remain independent of model confidence. ChatGPT assisted with planning, code examples, frontend code, documentation and synthetic test fixtures. AI-generated suggestions were not treated as verified results. Development and verification evidence is recorded separately, including failures and limitations. 
