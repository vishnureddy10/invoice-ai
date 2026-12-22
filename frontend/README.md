# InvoiceAia — Frontend

React + Vite + Axios + React Router + Lucide React. Designed for the existing InvoiceGuard AI Spring Boot/MySQL project, not a replacement for its backend.

## Run on Windows (CMD)

Requires a supported Node.js installation (Node 22 LTS or newer recommended for this bundle) and npm.

If using the supplied project archive, extract its `frontend` folder beside your `backend` folder. Do not overwrite existing work without reviewing it.

```cmd
cd frontend
npm ci
copy .env.example .env
npm run dev
```

Open http://localhost:5173. The default is demo mode: no Spring Boot server or AI API key is required. A fresh page reload resets demo data, including demo uploads and issue changes.

If starting from scratch rather than using this archive:

```cmd
mkdir frontend
cd frontend
npm create vite@latest . -- --template react
npm install
npm install axios react-router-dom lucide-react
```

Then copy the supplied source files, sample PDFs, environment example and Vite configuration into the project. The archive includes a package manifest and lockfile for a reproducible installation; using the archive avoids Vite version differences.

## Screens

- Dashboard: total invoices, extracted lifecycle records, potential duplicates, failures and recent invoices.
- Upload: one PDF/JPG/PNG under 10 MB, drag-and-drop and file picker, multipart request, transfer progress, result status, warnings and review link.
- Invoices: searchable, status-filterable list, links to review.
- Invoice review: original PDF or image alongside header fields, line items and source evidence, validation issues (resolution toggle) and audit history.

A green "Ready for approval" status only means the automated checks passed. It is not a payment decision. Approval/rejection actions and clerk field editing are not included in these four requested screens.

## Connecting to Spring Boot

Change .env to:

```properties
VITE_API_MODE=live
VITE_API_BASE_URL=/api
```

Restart Vite. Requests from the browser go to `/api` via the included Vite development proxy targeting `http://localhost:8080`. This avoids a cross-origin request in local development. Production hosting needs an equivalent reverse proxy or a correctly configured API URL and CORS policy; the Vite dev server is not a production proxy.

Demo and live data are never mixed. If a live endpoint is absent or fails, the screen shows a loading/error state instead of inventing real invoice data. Your known endpoint is POST /api/invoices/upload. The GET/PATCH contracts below are proposed and need to be implemented or adapted to your actual controllers.

| Method | Path | Expected response |
|---|---|---|
| POST | /api/invoices/upload | Existing workflow DTO (201, even if processing subsequently failed) |
| GET | /api/invoices | Array of summaries, newest or unsorted; the UI sorts |
| GET | /api/invoices/{id} | Full invoice detail DTO including arrays |
| GET | /api/invoices/{id}/file | Original binary PDF or image; correct Content-Type; authorized access |
| PATCH | /api/invoices/{id}/issues/{issueId} | Body `{"resolved":true}` or false; server updates the specific issue; any 2xx success, then UI reloads detail |

The backend should decide whether a resolution is allowed, validate and audit changes, and control invoice status. Never accept browser-side UI state as proof of validation. Serve original documents only to authorized clerks; never expose server paths, credentials or raw AI responses.

### Example summary response

```json
[
  {
    "id": 21,
    "originalFileName": "invoice.pdf",
    "vendorName": "Northwind Ltd",
    "invoiceNumber": "INV-101",
    "invoiceDate": "2026-12-01",
    "currency": "GBP",
    "totalAmount": 1180.00,
    "status": "READY_FOR_APPROVAL",
    "createdAt": "2026-12-21T10:00:00Z"
  }
]
```

Your existing InvoiceSummaryResponse may omit originalFileName. The UI accepts it as optional; extend the DTO if desired. The list implementation accepts an unpaginated array (or a Spring Page containing every record); partial paginated lists are explicitly rejected so dashboard counts are not misleading. For a production-scale system, use a dedicated summary endpoint and server-side pagination/filtering.

Extracted KPI includes EXTRACTED, READY_FOR_APPROVAL, NEEDS_REVIEW, APPROVED and REJECTED; it excludes potential duplicates, failed and processing records. Some duplicate records were extracted and others were blocked before extraction, so the status alone cannot distinguish them. A dedicated extraction-completed metric would be more precise.

### Example detail response

```json
{
  "id": 21,
  "originalFileName": "invoice.pdf",
  "contentType": "application/pdf",
  "pageCount": 1,
  "vendorName": "Northwind Ltd",
  "invoiceNumber": "INV-101",
  "invoiceDate": "2026-12-01",
  "dueDate": "2026-12-31",
  "currency": "GBP",
  "subtotal": 1000.00,
  "taxAmount": 180.00,
  "discountAmount": 0.00,
  "shippingAmount": 0.00,
  "totalAmount": 1180.00,
  "status": "NEEDS_REVIEW",
  "createdAt": "2026-12-21T10:00:00Z",
  "lineItems": [
    {
      "id": 1,
      "lineNumber": 1,
      "description": "Office chairs",
      "quantity": 5,
      "unitPrice": 200,
      "amount": 1000,
      "sourcePage": 1,
      "sourceEvidence": "Office chairs | 5 | 200.00 | 1,000.00"
    }
  ],
  "validationIssues": [
    {
      "id": 1,
      "issueType": "MISSING_EVIDENCE",
      "severity": "WARNING",
      "fieldName": "invoiceNumber",
      "message": "Verify the invoice number against the document.",
      "resolved": false
    }
  ],
  "auditLogs": [
    {
      "id": 1,
      "action": "INVOICE_UPLOADED",
      "performedBy": "DEMO_CLERK",
      "details": "Invoice uploaded.",
      "createdAt": "2026-12-21T10:00:00Z"
    }
  ]
}
```

Return these as DTOs rather than exposing JPA entities or lazy collections. The preview retrieves a Blob over Axios, validates its media type, and revokes the object URL when no longer used. The native PDF viewer depends on browser support. Use the open-in-new-tab control as a fallback; it does not extract PDF text or annotate it. Source page navigation requests a PDF fragment and depends on browser viewer support.

### Upload response

```json
{
  "invoiceId": 21,
  "originalFileName": "invoice.pdf",
  "status": "POTENTIAL_DUPLICATE",
  "duplicate": true,
  "matchingInvoiceIds": [12],
  "documentType": "DIGITAL_PDF",
  "pageCount": 1,
  "visionRequired": false,
  "message": "Invoice verification completed: POTENTIAL_DUPLICATE"
}
```

Axios sends the field `file` as FormData. Browser-generated multipart boundaries are used. Upload progress is transfer progress, not AI progress. While Spring Boot processes the invoice synchronously, the UI shows waiting for extraction. For a timeout or an uncertain result, check the list before retrying to avoid creating duplicate records.

## Tests

```cmd
npm test
npm run build
```

The included five Node tests check the KPI status definition, missing/zero amounts, IDs, calendar dates, and sorting. They do not assert AI extraction accuracy or backend integration. Actual Spring Boot endpoints and native PDF rendering require local verification.

In demo mode, try invoice INV-102 to inspect a total mismatch and toggle issue resolution. The audit timeline shows the simulated update. Demo INV-101 is ready for approval, and inv-101 demonstrates a potential duplicate. New demo uploads retain the selected original for preview but deliberately remain UPLOADED: no AI call is made.

The public demo PDFs are synthetic fixtures and safe to commit. Do not commit real council invoices, API keys, `.env`, or uploaded invoice files.

## AI assistance and decisions

ChatGPT helped design and generate this frontend and test examples. The frontend is a lightweight client of the existing Java verification pipeline. Demo data is explicit, financial decisions remain server-side, and issue resolution is not approval. The synchronous upload flow, mock fixtures and native viewer are MVP choices.
