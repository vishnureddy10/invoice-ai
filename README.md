# The Invoice That Almost Got Paid: Vishnu Reddy

**Project: InvoiceAia — AI-Powered Invoice Processing and Duplicate Detection**

## The problem, in my words

A city council receives hundreds of supplier invoices every week. Manually transferring invoice information into payment systems is time-consuming and introduces opportunities for human error, including duplicate payments.

The problem is not simply extracting information from documents. It is ensuring that the extracted information is reliable enough to support financial decisions.

InvoiceAia addresses this by combining AI-powered document extraction, deterministic validation, duplicate detection and human review. The application assists clerks in making informed decisions rather than automatically authorizing payments.

## Questions I asked (and the answers), and questions I'd still ask

Before implementation, I identified several questions that would influence the system's design:

- What determines whether two invoices are duplicates?
- Which invoice fields are mandatory?
- What document formats and scan qualities must be supported?
- What should happen when the AI extracts incorrect information?
- Who has the authority to approve or reject invoices?
- Can sensitive invoice information be processed using external AI services?
- Is historical payment information available for duplicate detection?

No direct stakeholder answers were available beyond the challenge description. I therefore documented reasonable assumptions and proceeded with a manageable MVP.

For the complete analysis, see [Questions & Assumptions](docs/QUESTIONS_AND_ASSUMPTIONS.md).

## Assumptions I made

- Each uploaded document contains one invoice.
- An invoice number is unique within a particular supplier.
- Identical file hashes and matching supplier names and invoice numbers indicate potential duplicates.
- Extracted information must undergo validation before approval.
- Missing or inconsistent information requires human review.
- The clerk retains responsibility for the final approval decision.
- The application does not execute actual payments.
- Synthetic invoices are used for testing to avoid exposing sensitive supplier information.

## What I built and how to run it

InvoiceAia is a full-stack web application designed to simplify invoice processing and identify potential duplicate payments.

### Technology stack

- **Frontend:** React.js, Vite, Axios
- **Backend:** Java, Spring Boot, Spring Data JPA
- **Database:** MySQL
- **AI integration:** Spring AI and Google Gemini
- **Document processing:** Apache PDFBox

### Core features

- Invoice PDF upload and processing.
- AI-powered extraction of invoice headers, dates, line items and financial totals.
- Digital and scanned PDF processing.
- SHA-256 file-based duplicate detection.
- Business-based duplicate detection.
- Mandatory field and financial arithmetic validation.
- Split-screen invoice review with original document preview.
- Validation issues and audit history.
- Human review and approval workflow.

### Running the application

**Prerequisites:** JDK compatible with the backend, MySQL, Maven, Node.js and a Gemini API key.

1. Clone this repository.
2. Configure the MySQL connection and Gemini API credentials in the backend.
3. Start the Spring Boot application on port 8080.
4. Navigate to the frontend directory and run:

```bash
npm install
npm run dev
```

5. Configure the frontend for live API mode.
6. Open `http://localhost:5173`.

API credentials and database passwords must be configured locally and are not included in the repository.

For additional technical details, see [System Architecture](docs/ARCHITECTURE.md).

## How I checked it works

I prepared nine synthetic invoice test cases covering:

- Clean digital invoices.
- Clear scanned invoices.
- Low-quality, skewed scans.
- Identical file duplicates.
- Business-level duplicates with different document layouts.
- Incorrect financial totals.
- Missing mandatory fields.
- Multipage invoices.
- Misleading instructions embedded in invoice documents.

The verification approach compares actual extracted information against the original invoice and independently established expected values.

The verification log records expected results, observed results, discrepancies, verification methods and test verdicts.

- [Verification Log](docs/VERIFICATION_LOG.md)
- [Sample Test Invoices](test-invoices/)
- [Application Screenshots](screenshots/)

## How I used AI tools

AI was used in two distinct ways.

**Within the application:** Google Gemini, integrated through Spring AI, extracts structured information from unstructured invoice documents.

**During development:** ChatGPT assisted with requirement analysis, architectural decisions, implementation guidance, debugging, frontend development, synthetic test invoice generation and documentation.

AI-generated suggestions were reviewed during implementation. Deterministic Java validation and human review were incorporated because AI-generated extraction results cannot always be considered accurate.

During development, I encountered AI provider availability and model configuration errors, including HTTP 404 and HTTP 503 responses. These reinforced the importance of handling extraction failures without approving unreliable invoices.

## What I'd do next with more time

- Implement authentication and role-based access control.
- Integrate historical payment records and supplier master data.
- Improve duplicate detection using more sophisticated supplier matching.
- Evaluate extraction performance using a larger, representative invoice dataset.
- Introduce asynchronous invoice processing for higher workloads.
- Expand automated integration and end-to-end testing.
- Introduce production-grade data privacy and document retention controls.

## Demo

[Watch the InvoiceAia demonstration video](YOUR_VIDEO_LINK_HERE)
