## Verification Log

### Phase 2 — Persistence Integration Test (`InvoicePersistenceTest`)

- **Date:** 2026-12-21
- **Test Class / Method:** `com.invoiceguard.InvoicePersistenceTest#shouldSaveInvoiceWithLineItems`
- **Type:** Technical integration test (does not count toward the five required invoice extraction tests)
- **Command / Runner:** STS JUnit Test / `.\mvnw.cmd test`
- **Status:** `PASS `
- **Summary:**
  - Ran `InvoicePersistenceTest#shouldSaveInvoiceWithLineItems` (Tests run: 1, Failures: 0, Errors: 0).
  - Confirmed saving an `Invoice` with an `InvoiceLineItem`, clearing the `EntityManager`, and reloading it by ID with status `UPLOADED`, 1 line item, and description `"Office Chairs"`.

### Phase 3 — Invoice Upload Verification

| Test ID | Scenario | Expected result | Actual result |
| :--- | :--- | :--- | :--- |
| UP-01 | Valid PDF upload | 201, UPLOADED | Pending |
| UP-02 | Valid PNG upload | 201, UPLOADED | Pending |
| UP-03 | Identical file uploaded again | POTENTIAL_DUPLICATE | Pending |
| UP-04 | Renamed identical file | POTENTIAL_DUPLICATE | Pending |
| UP-05 | Empty file | 400 | Pending |
| UP-06 | Text file renamed to PDF | 415 | Pending |
| UP-07 | File larger than 10 MB | 413 | Pending |
| UP-08 | Invalid filename | 400 | Pending |
| UP-09 | Duplicate audit history | Audit record created | Pending |
| UP-10 | Database failure during upload | File cleanup attempted | Pending |



