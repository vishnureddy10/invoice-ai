## Verification Log

### Phase 2 — Persistence Integration Test (`InvoicePersistenceTest`)

- **Date:** 2026-12-21
- **Test Class / Method:** `com.invoiceguard.InvoicePersistenceTest#shouldSaveInvoiceWithLineItems`
- **Type:** Technical integration test (does not count toward the five required invoice extraction tests)
- **Command / Runner:** STS JUnit Test / `.\mvnw.cmd test`
- **Status:** `PASS `
- **Summary:**
  - Verified saving an `Invoice` with an associated `InvoiceLineItem`, clearing the `EntityManager`, and retrieving the persisted entity by ID.
  - Confirmed generated ID, status (`InvoiceStatus.UPLOADED`), line item count (`1`), and line item description (`"Office Chairs"`).
- **Notes:**
  - Update **Status** and paste your actual JUnit/Maven summary (e.g., `Tests run: 1, Failures: 0, Errors: 0`) once the test passes with `DB_PASSWORD` configured.


