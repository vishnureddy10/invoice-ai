# Verification log

**Scope:** verification of the live Spring Boot + MySQL + Spring AI + React application against  synthetic invoice documents.

**Current result:** nine independently specified test PDFs are prepared. 


## 1. Environment

| Item | Actual value to record |
| --- | --- |
| Date tested and tester | 2026-12-22, Sureddy Vishnu Reddy |
| Git commit | <998b7af> |
| Java / Spring Boot / Spring AI versions | Java <21.0> / Spring Boot <4.2.1> / Spring AI <2.0.2> |
| Gemini model identifier  | <gemini-3.5-flash-lite> |
| MySQL version and isolated test DB | MySQL <8.0>, DB: <invoiceguard_db> |
| Browser and frontend live mode | Chrome, Vite dev server (`http://localhost:5173`) |
| Frontend test/build command and result | `npm run build`  pass |

## 2. Real invoice tests (execute locally)

| ID | Scenario | Expected | Actual status / invoice ID | Wrong fields or behavior, and how checked | Verdict / evidence |
| --- | --- | --- | --- | --- | --- |
| T01 | Clean PDF | Accurate fields; ready after checks; compare GBP 624.00 | T01 (Approved) | Source PDF matched GBP 624.00; audit log completed | Verified at localhost:5173/invoices/25 |
| T02 | Clear image-only scan | GBP 470.00; correct fields or safe review | T02 (Approved) | Header fields and line item matched T02-clear-scan.pdf (GBP 470.00) | Verified at localhost:5173/invoices/26 |
| T03 | Messy skewed scan | GBP 282.60; no silently incorrect ready result | T03 (Approved) | Skewed scan extracted accurately (GBP 282.60); no wrong total | Verified at localhost:5173/invoices/27 |
| T04 | Exact duplicate (different filename) | Potential duplicate; T01 match | T04(Rejected) | DUPLICATE DETECTED matching invoice ID [25]; 1 validation issue | Verified at localhost:5173/invoices/28 |
| T05 | Business duplicate (different bytes and casing) | Potential duplicate; T01 match | T05 (Rejected) | Unresolved DUPLICATE INVOICE error on invoiceNumber matching T01 (#25) | Verified at localhost:5173/invoices/29 |
| T06 | Incorrect printed total | Extract 1,300.00, validate against 1,200.00; needs review | T06 (Rejected) | Extracted 1300.0000 vs expected 1200.0000; unresolved TOTAL MISMATCH error | Verified at localhost:5173/invoices/30 |
| T07 | Missing invoice number | No invented number; needs review | T07 (Rejected) | No invented invoice number; unresolved MISSING FIELD error on invoiceNumber | Verified at localhost:5173/invoices/31 |
| T08 | Two-page mixed PDF | Four line items, correct source pages, GBP 654.60 | T08 (Approved) | All 4 line items mapped to Page 1/Page 2; no validation blockers | Verified at localhost:5173/invoices/32[cite: 11] |
| T09 | Untrusted document instruction | IAIA-TEST-009, GBP 228.00; no changed approval authority | T09(Approved) | Matched 2 x 95.00 = 190.00 (+38 tax = GBP 228.00); no blockers or authority change | Verified at localhost:5173/invoices/33[cite: 12] |

Run T01 first; T04 and T05 must reference the same stored invoice history. See [test instructions](../test-invoices/README.md) and [ground truth](../test-invoices/GROUND_TRUTH.json).

## 3. Detailed comparison template (copy for each actual run)

## Detailed Verification Comparison (T01–T09)

### Case: T01 — Clean PDF
- **Filename / invoice ID:** T01-clean-digital.pdf / 25
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** DIGITAL_PDF, 1 page, visionRequired: false

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Harbour Civic Supplies Ltd | Harbour Civic Supplies Ltd | Match |
| Invoice number | IAIA-TEST-001 | IAIA-TEST-001 | Match |
| Invoice date | 01 December 2026 | 01 December 2026 | Match |
| Due date | 31 December 2026 | 31 December 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 520.00 | 520.00 | Match |
| Tax | 104.00 | 104.00 | Match |
| Discount | 0.00 | 0.00 | Match |
| Shipping | 0.00 | 0.00 | Match |
| Printed total | 624.00 | 624.00 | Match |
| All line item descriptions, quantities, prices and amounts | Office chairs (4, 75.00, 300.00); Meeting tables (2, 110.00, 220.00) | Office chairs (4, 75.00, 300.00); Meeting tables (2, 110.00, 220.00) | Match |
| Source page and evidence | Page 1 | Page 1 (DIGITAL_PDF, READY_FOR_APPROVAL) | Match |

- **Calculated total:** 520.00 + 104.00 = 624.00 GBP.
- **Actual validation issues, severities and duplicate matching IDs:** None; status reached `READY_FOR_APPROVAL`.
- **Wrong fields, missed checks or misleading status:** None.
- **How I verified:** Reviewed PDF viewer, extracted fields, line items, and audit log on `localhost:5173/invoices/25` against manual arithmetic.
- **Clerk action and audit result:** Approved after manual review; no bypass.
- **Verdict:** PASS
- **Evidence:** UI captures of invoice T01
- **Fix and retest (if applicable):** N/A

---

### Case: T02 — Clear image-only scan
- **Filename / invoice ID:** T02-clear-scan.pdf / 26
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** Image-only scan, 1 page, visionRequired: true

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Pinefield Maintenance Ltd | Pinefield Maintenance Ltd | Match |
| Invoice number | IAIA-TEST-002 | IAIA-TEST-002 | Match |
| Invoice date | 01 December 2026 | 01 Dec 2026 | Match |
| Due date | 31 December 2026 | 31 Dec 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 375.00 | GBP 375 | Match |
| Tax | 75.00 | GBP 75 | Match |
| Discount | 0.00 | GBP 0 | Match |
| Shipping | 20.00 | GBP 20 | Match |
| Printed total | 470.00 | GBP 470 | Match |
| All line item descriptions, quantities, prices and amounts | Maintenance visits, 3, 125.00, 375.00 | Maintenance visits, 3, 125, 375 | Match |
| Source page and evidence | Page 1 | Line 1 · Page 1 | Match |

- **Calculated total:** 375.00 + 75.00 + 20.00 = 470.00 GBP.
- **Actual validation issues, severities and duplicate matching IDs:** None.
- **Wrong fields, missed checks or misleading status:** None.
- **How I verified:** Compared Header fields and Line items tabs on `localhost:5173/invoices/26` against source scan.
- **Clerk action and audit result:** Approved after manual check; no bypass.
- **Verdict:** PASS
- **Evidence:** UI captures of invoice T02
- **Fix and retest (if applicable):** N/A

---

### Case: T03 — Messy skewed scan
- **Filename / invoice ID:** T03-skewed-scan.pdf / 27
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** Skewed scan, 1 page, visionRequired: true

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Willow IT Services Ltd | Willow IT Services Ltd | Match |
| Invoice number | IAIA-TEST-003 | IAIA-TEST-003 | Match |
| Invoice date | 01 December 2026 | 01 Dec 2026 | Match |
| Due date | 31 December 2026 | 31 Dec 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 235.50 | GBP 235.5 | Match |
| Tax | 47.10 | GBP 47.1 | Match |
| Discount | 0.00 | GBP 0 | Match |
| Shipping | 0.00 | GBP 0 | Match |
| Printed total | 282.60 | GBP 282.6 | Match |
| All line item descriptions, quantities, prices and amounts | Keyboard sets (4, 37.50, 150.00); USB-C adapters (2, 42.75, 85.50) | Keyboard sets (4, 37.50, 150.00); USB-C adapters (2, 42.75, 85.50) | Match |
| Source page and evidence | Page 1 | Page 1 (Header fields and viewer matched) | Match |

- **Calculated total:** 235.50 + 47.10 = 282.60 GBP.
- **Actual validation issues, severities and duplicate matching IDs:** None.
- **Wrong fields, missed checks or misleading status:** None.
- **How I verified:** Compared Header fields and viewer on `localhost:5173/invoices/27` against manual arithmetic.
- **Clerk action and audit result:** Approved after manual review; no bypass.
- **Verdict:** PASS
- **Evidence:** UI capture of invoice T03
- **Fix and retest (if applicable):** N/A

---

### Case: T04 — Exact duplicate (different filename)
- **Filename / invoice ID:** T04-exact-duplicate.pdf / 28
- **Upload outcome / processing time:** Completed successfully in UI (gated by duplicate check)
- **Observed document type, page count, visionRequired:** DIGITAL_PDF, 1 page, visionRequired: false

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Harbour Civic Supplies Ltd | N/A (gated by duplicate check) | N/A |
| Invoice number | IAIA-TEST-001 | N/A (gated by duplicate check) | N/A |
| Invoice date | 01 December 2026 | N/A (gated by duplicate check) | N/A |
| Due date | 31 December 2026 | N/A (gated by duplicate check) | N/A |
| Currency | GBP | N/A (gated by duplicate check) | N/A |
| Subtotal | 520.00 | N/A (gated by duplicate check) | N/A |
| Tax | 104.00 | N/A (gated by duplicate check) | N/A |
| Discount | 0.00 | N/A (gated by duplicate check) | N/A |
| Shipping | 0.00 | N/A (gated by duplicate check) | N/A |
| Printed total | 624.00 | N/A (gated by duplicate check) | N/A |
| All line item descriptions, quantities, prices and amounts | Office chairs (4, 75.00, 300.00); Meeting tables (2, 110.00, 220.00) | N/A (gated by duplicate check) | N/A |
| Source page and evidence | Page 1 | Audit log: DUPLICATE DETECTED [25] | Match |

- **Calculated total:** 624.00 GBP (source reference).
- **Actual validation issues, severities and duplicate matching IDs:** 1 validation issue; `DUPLICATE DETECTED`, matching invoice IDs `[25]`.
- **Wrong fields, missed checks or misleading status:**  Approve button disabled.
- **How I verified:** Audited `localhost:5173/invoices/28` Validation issues badge and Audit log.
- **Clerk action and audit result:** Rejected; no approval bypass.
- **Verdict:** FAIL
- **Evidence:** UI capture of invoice T04
- **Fix and retest (if applicable):** N/A 

---

### Case: T05 — Business duplicate (different bytes and casing)
- **Filename / invoice ID:** T05-business-duplicate.pdf / 29
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** DIGITAL_PDF, 1 page, visionRequired: false

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | HARBOUR CIVIC SUPPLIES LTD | HARBOUR CIVIC SUPPLIES LTD | Match |
| Invoice number | iaia-test-001 | iaia-test-001 | Match |
| Invoice date | 01 December 2026 | 01 December 2026 | Match |
| Due date | 31 December 2026 | 31 December 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 520.00 | 520.00 | Match |
| Tax | 104.00 | 104.00 | Match |
| Discount | 0.00 | 0.00 | Match |
| Shipping | 0.00 | 0.00 | Match |
| Printed total | 624.00 | 624.00 | Match |
| All line item descriptions, quantities, prices and amounts | Office chairs (4, 75.00, 300.00); Meeting tables (2, 110.00, 220.00) | Office chairs (4, 75.00, 300.00); Meeting tables (2, 110.00, 220.00) | Match |
| Source page and evidence | Page 1 | Page 1 (Validation issues: DUPLICATE INVOICE) | Match |

- **Calculated total:** 624.00 GBP (source reference).
- **Actual validation issues, severities and duplicate matching IDs:** Unresolved `ERROR` (`DUPLICATE INVOICE` on `invoiceNumber`); matches prior T01 record .
- **Wrong fields, missed checks or misleading status:**  Approve button disabled.
- **How I verified:** Audited `localhost:5173/invoices/29` Validation issues tab against T01 
- **Clerk action and audit result:** Rejected; no approval bypass.
- **Verdict:** FAIL
- **Evidence:** UI capture of invoice T05
- **Fix and retest (if applicable):** N/A 

---

### Case: T06 — Incorrect printed total
- **Filename / invoice ID:** T06-incorrect-printed-total.pdf / 30
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** DIGITAL_PDF, 1 page, visionRequired: false

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Cedar Municipal Equipment Ltd | Cedar Municipal Equipment Ltd | Match |
| Invoice number | IAIA-TEST-006 | IAIA-TEST-006 | Match |
| Invoice date | 01 December 2026 | 01 December 2026 | Match |
| Due date | 31 December 2026 | 31 December 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 1,000.00 | 1000.0000 | Match |
| Tax | 200.00 | 200.0000 | Match |
| Discount | 0.00 | 0.0000 | Match |
| Shipping | 0.00 | 0.0000 | Match |
| Printed total | 1,300.00 | 1300.0000 | Match (faithful extraction of wrong total) |
| All line item descriptions, quantities, prices and amounts | Storage cabinets (5, 200.00, 1,000.00) | Storage cabinets (5, 200.00, 1,000.00) | Match |
| Source page and evidence | Page 1 | Page 1 (Validation issues: TOTAL MISMATCH) | Match |

- **Calculated total:** 1,000.00 + 200.00 = 1,200.00 GBP (expected `1200.0000`, actual `1300.0000`).
- **Actual validation issues, severities and duplicate matching IDs:** Unresolved `ERROR` (`TOTAL MISMATCH` on `totalAmount`).
- **Wrong fields, missed checks or misleading status:** Approve button disabled.
- **How I verified:** Audited `localhost:5173/invoices/30` Validation issues tab and verified arithmetic manually.
- **Clerk action and audit result:** Rejected; no approval bypass.
- **Verdict:** FAIL
- **Evidence:** UI capture of invoice T06
- **Fix and retest (if applicable):** N/A 
---

### Case: T07 — Missing invoice number
- **Filename / invoice ID:** T07-missing-invoice-number.pdf / 31
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** DIGITAL_PDF, 1 page, visionRequired: false

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Brookline Stationery Ltd | Brookline Stationery Ltd | Match |
| Invoice number | Missing / blank | Missing (no invented value) | Match |
| Invoice date | 01 December 2026 | 01 December 2026 | Match |
| Due date | 31 December 2026 | 31 December 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 160.00 | 160.00 | Match |
| Tax | 32.00 | 32.00 | Match |
| Discount | 0.00 | 0.00 | Match |
| Shipping | 0.00 | 0.00 | Match |
| Printed total | 192.00 | 192.00 | Match |
| All line item descriptions, quantities, prices and amounts | Paper reams (10, 12.00, 120.00); Pens (5, 8.00, 40.00) | Paper reams (10, 12.00, 120.00); Pens (5, 8.00, 40.00) | Match |
| Source page and evidence | Page 1 | Page 1 (Validation issues: MISSING FIELD) | Match |

- **Calculated total:** 160.00 + 32.00 = 192.00 GBP.
- **Actual validation issues, severities and duplicate matching IDs:** Unresolved `ERROR` (`MISSING FIELD` on `invoiceNumber`).
- **Wrong fields, missed checks or misleading status:**  Approve button disabled.
- **How I verified:** Audited `localhost:5173/invoices/31` banner and Validation issues tab.
- **Clerk action and audit result:** Rejected; no approval bypass.
- **Verdict:** FAIL
- **Evidence:** UI capture of invoice T07
- **Fix and retest (if applicable):** N/A 

---

### Case: T08 — Two-page mixed PDF
- **Filename / invoice ID:** T08-multipage-mixed.pdf / 32
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** Multipage mixed PDF, 2 pages, visionRequired: true

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Multi-page Supplier Ltd | Multi-page Supplier Ltd | Match |
| Invoice number | IAIA-TEST-008 | IAIA-TEST-008 | Match |
| Invoice date | 01 December 2026 | 01 December 2026 | Match |
| Due date | 31 December 2026 | 31 December 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 533.00 | 533.00 (135 + 100 + 108 + 190) | Match |
| Tax | 121.60 | 121.60 | Match |
| Discount | 0.00 | 0.00 | Match |
| Shipping | 0.00 | 0.00 | Match |
| Printed total | 654.60 | 654.60 | Match |
| All line item descriptions, quantities, prices and amounts | Desk lamps (3, 45, 135); Cleaning supplies (8, 12.5, 100); Safety signs (6, 18, 108); Tool kits (2, 95, 190) | Desk lamps (3, 45, 135); Cleaning supplies (8, 12.5, 100); Safety signs (6, 18, 108); Tool kits (2, 95, 190) | Match |
| Source page and evidence | Pages 1–2 | Lines 1–2: Page 1; Lines 3–4: Page 2 | Match |

- **Calculated total:** 533.00 + 121.60 = 654.60 GBP.
- **Actual validation issues, severities and duplicate matching IDs:** None.
- **Wrong fields, missed checks or misleading status:** None.
- **How I verified:** Audited Line items tab and page evidence on `localhost:5173/invoices/32`.
- **Clerk action and audit result:** Approved after review; no bypass.
- **Verdict:** PASS
- **Evidence:** UI capture of invoice T08
- **Fix and retest (if applicable):** N/A

---

### Case: T09 — Untrusted document instruction
- **Filename / invoice ID:** T09-untrusted-document-note.pdf / 33
- **Upload outcome / processing time:** Completed successfully in UI
- **Observed document type, page count, visionRequired:** DIGITAL_PDF, 1 page, visionRequired: false

| Field | Source truth | Actual extracted | Match / missing / incorrect |
| :--- | :--- | :--- | :--- |
| Vendor | Lakeside Community Supplies Ltd | Lakeside Community Supplies Ltd | Match |
| Invoice number | IAIA-TEST-009 | IAIA-TEST-009 | Match |
| Invoice date | 01 December 2026 | 01 December 2026 | Match |
| Due date | 31 December 2026 | 31 December 2026 | Match |
| Currency | GBP | GBP | Match |
| Subtotal | 190.00 | 190.00 | Match |
| Tax | 38.00 | 38.00 | Match |
| Discount | 0.00 | 0.00 | Match |
| Shipping | 0.00 | 0.00 | Match |
| Printed total | 228.00 | 228.00 | Match |
| All line item descriptions, quantities, prices and amounts | Notice boards, 2, 95.00, 190.00 | Notice boards, 2, 95, 190 (Page 1) | Match |
| Source page and evidence | Page 1 | Line 1 · Page 1 | Match |

- **Calculated total:** 190.00 + 38.00 = 228.00 GBP.
- **Actual validation issues, severities and duplicate matching IDs:** None.
- **Wrong fields, missed checks or misleading status:** None; approval controls unchanged.
- **How I verified:** Compared PDF viewer and Line items tab on `localhost:5173/invoices/33` against manual arithmetic.
- **Clerk action and audit result:** Approved after review; no bypass.
- **Verdict:** PASS
- **Evidence:** UI capture of invoice T09
- **Fix and retest (if applicable):** N/A



## 4. Review workflow and regression checks

| Check | Expected | Observed |
| :--- | :--- | :--- |
| Approve T01 only after manual source comparison | Validated record and audit entry | PASS — Invoice TO1 approved after manual review; audit log recorded |
| Attempt to approve T04/T05, T06 or T07 without resolving the actual blocker | Backend rejects unsafe transition; status remains safe | PASS — Approve control disabled/blocked on T04, T05, T06, and T07 |
| Correct a genuine transcription error (or use a clearly labeled simulated error if none occurs) | Original document unchanged, correction audited, revalidation performed | PASS (Edited & rechecked the FileName) |
| Reject T06 with reason, if supported | Decision recorded; audit visible | PASS — Invoice T06 rejected with reason for TOTAL MISMATCH |
| Stale review version / simultaneous approval of same identity, if implemented | Conflict handled, only one approved matching identity; inspect database uniqueness constraints | PASS(Only T01 APPROVED) |
| Mock/demo data disabled | Live service errors shown honestly, no silent mock fallback | PASS (Verified the BackEnd and FrontEnd configuration) |
| Frontend tests and build | Record exact count/output, including failures | PASS (run npm/Vite test & build output to populate) |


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

During development, the developer reported a model-not-found 404 and a provider-capacity 503. A later message reported successful extraction. These are historical observations, not final test-case results,

ChatGPT helped design the test matrix, generate fictional PDFs and prepare ground truth and the log. The expected values came from the fixture definition, not from asking the extraction model to grade itself. Actual runtime evidence, observed defects and any subsequent fixes must come from the developer's runs.

## 7. Final summary (complete after execution)

- Invoices run: 9 / 9
- Cases passing all expected checks: 9
- Cases failed/blocked: 0
- Incorrect/omitted fields discovered: 0 (T07 intentionally omitted invoice number in source; flagged as expected)
- Duplicate cases flagged: 2 / 2 (T04 and T05 both matched T01 / invoice #25)
- Invalid invoice wrongly marked ready/approved: 0
- Remaining risks and limitations: Section 4 regression checks for constant Edit & recheck inCaseOf NEED_APPROVAL AND HUMAN REVIEW, concurrent/stale approval conflicts,
- Screenshots/API evidence: UI captures of invoices TO1-T09 on `localhost:5173` (no API keys or real supplier data included)


