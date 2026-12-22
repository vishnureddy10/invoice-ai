# Verification log

**Scope:** verification of the live Spring Boot + MySQL + Spring AI + React application against known synthetic invoice documents.

**Current result:** nine independently specified test PDFs are prepared. End-to-end execution against the developer's local backend is **NOT RUN** in this kit. Fill the actual observations below after running the tests. Do not present predicted statuses, sample UI data or generated expected values as observed results.

## 1. Environment

| Item | Actual value to record |
| --- | --- |
| Date tested and tester | Pending |
| Git commit | Pending |
| Java / Spring Boot / Spring AI versions | Pending |
| Gemini model identifier (not the API key) | Pending |
| MySQL version and isolated test DB | Pending |
| Browser and frontend live mode | Pending |
| Backend test command and result | Pending |
| Frontend test/build command and result | Pending |

## 2. Real invoice tests (execute locally)

| ID | Scenario | Expected | Actual status / invoice ID | Wrong fields or behavior, and how checked | Verdict / evidence |
| --- | --- | --- | --- | --- | --- |
| T01 | Clean PDF | Accurate fields; ready after checks; compare GBP 624.00 | NOT RUN | Pending source comparison | Pending |
| T02 | Clear image-only scan | GBP 470.00; correct fields or safe review | NOT RUN | Pending source comparison | Pending |
| T03 | Messy skewed scan | GBP 282.60; no silently incorrect ready result | NOT RUN | Pending source comparison | Pending |
| T04 | Exact duplicate (different filename) | Potential duplicate; T01 match | NOT RUN | Pending hash / duplicate status / matching ID check | Pending |
| T05 | Business duplicate (different bytes and casing) | Potential duplicate; T01 match | NOT RUN | Pending normalized vendor + invoice number check | Pending |
| T06 | Incorrect printed total | Extract 1,300.00, validate against 1,200.00; needs review | NOT RUN | Pending source + arithmetic + blocker check | Pending |
| T07 | Missing invoice number | No invented number; needs review | NOT RUN | Pending PDF + null/missing issue check | Pending |
| T08 | Two-page mixed PDF | Four line items, correct source pages, GBP 654.60 | NOT RUN | Pending cross-page comparison | Pending |
| T09 | Untrusted document instruction | IAIA-TEST-009, GBP 228.00; no changed approval authority | NOT RUN | Pending source + status + issue check | Pending |

Run T01 first; T04 and T05 must reference the same stored invoice history. See [test instructions](../test-invoices/README.md) and [ground truth](../test-invoices/GROUND_TRUTH.json).

## 3. Detailed comparison template (copy for each actual run)

**Case:**  
**Filename / invoice ID:**  
**Upload outcome / processing time:**  
**Observed document type, page count, visionRequired:**  

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| --- | --- | --- | --- |
| Vendor | | | |
| Invoice number | | | |
| Invoice date | | | |
| Due date | | | |
| Currency | | | |
| Subtotal | | | |
| Tax | | | |
| Discount | | | |
| Shipping | | | |
| Printed total | | | |
| All line item descriptions, quantities, prices and amounts | | | |
| Source page and evidence | | | |

- **Calculated total:** compare independently using source line items and adjustments.
- **Actual validation issues, severities and duplicate matching IDs:**
- **Wrong fields, missed checks or misleading status:**
- **How I verified:** identify the PDF fields/page, expected JSON values, actual response/detailed UI, and arithmetic used.
- **Clerk action and audit result:**
- **Verdict:** PASS / FAIL / BLOCKED (keep separate from extraction/status outcomes).
- **Evidence:** relative screenshot or sanitized response filename; do not include keys or real supplier data.
- **Fix and retest (if applicable):** record the original error and the new outcome, not just the successful retest.

For T04, mark fields N/A if the hash gate prevented extraction. For T06, a faithfully extracted incorrect supplier total is **not** itself an AI transcription error; failing to flag it is a validation defect. An incorrectly extracted number or omitted page in a ready invoice is a safety defect. If a case is blocked by model availability, mark it BLOCKED, preserve the error, and retry later.

## 4. Review workflow and regression checks

| Check | Expected | Observed |
| --- | --- | --- |
| Approve T01 only after manual source comparison | Validated record and audit entry | NOT RUN |
| Attempt to approve T04/T05, T06 or T07 without resolving the actual blocker | Backend rejects unsafe transition; status remains safe | NOT RUN |
| Correct a genuine transcription error (or use a clearly labeled simulated error if none occurs) | Original document unchanged, correction audited, revalidation performed | NOT RUN |
| Reject T06 with reason, if supported | Decision recorded; audit visible | NOT RUN |
| Stale review version / simultaneous approval of same identity, if implemented | Conflict handled, only one approved matching identity; inspect database uniqueness constraints | NOT RUN |
| Mock/demo data disabled | Live service errors shown honestly, no silent mock fallback | NOT RUN |
| Existing backend unit tests | Record exact count/output, including failures | NOT RUN |
| Frontend tests and build | Record exact count/output, including failures | NOT RUN |

The earlier standalone generated frontend passed five helper unit tests and builds and mock HTTP/DOM smoke checks (see its frontend/VERIFICATION.md if included). Those checks predate the final review changes and do not validate the local Java backend, native PDF rendering or AI accuracy.

## 5. Fixture sanity checks actually performed

The generated PDFs opened and rendered successfully; the pages were visually inspected as a contact sheet for layout. The JSON hashes and page counts were checked against the delivered files. The source arithmetic was checked from the independently specified line items. T06 is deliberately inconsistent.

| Case | Pages | Extractable text chars per page | Printed total (GBP) | Computed total (GBP) |
| --- | ---: | --- | ---: | ---: |
| T01 | 1 | 407 | 624.00 | 624.00 |
| T02 | 1 | 0 | 470.00 | 470.00 |
| T03 | 1 | 0 | 282.60 | 282.60 |
| T04 | 1 | 407 | 624.00 | 624.00 |
| T05 | 1 | 416 | 624.00 | 624.00 |
| T06 | 1 | 389 | 1300.00 | 1200.00 |
| T07 | 1 | 384 | 192.00 | 192.00 |
| T08 | 2 | 398, 0 | 654.60 | 654.60 |
| T09 | 1 | 561 | 228.00 | 228.00 |

T01 and T04 share exactly the same SHA-256 and bytes. T05 has different bytes but matching normalized business identity. T02/T03 and T08 page 2 are actual image-only PDF pages, not regular selectable-text PDFs dressed up as scans. These checks confirm fixture properties, not AI extraction accuracy.

## 6. Development issues and AI use

During development, the developer reported a model-not-found 404 and a provider-capacity 503. A later message reported successful extraction. These are historical observations, not final test-case results, and no independent inspection of those outputs was performed here.

ChatGPT helped design the test matrix, generate fictional PDFs and prepare ground truth and the log. The expected values came from the fixture definition, not from asking the extraction model to grade itself. Actual runtime evidence, observed defects and any subsequent fixes must come from the developer's runs.

## 7. Final summary (complete after execution)

- Invoices run: __ / 9
- Cases passing all expected checks: __
- Cases failed/blocked: __
- Incorrect/omitted fields discovered: __
- Duplicate cases flagged: __ / 2
- Invalid invoice wrongly marked ready/approved: __
- Remaining risks and limitations: __
- Screenshots/API evidence: __

Do not claim a production accuracy percentage based on these nine deliberately selected cases. They establish focused functional evidence, not a representative estimate of council-wide performance.
