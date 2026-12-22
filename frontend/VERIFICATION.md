# Frontend verification

The following checks were run on a standalone copy of the generated frontend on 22 December 2026. They are **frontend tests**, not evidence of the AI model's extraction accuracy.

| Check | Observed result | Method |
| --- | --- | --- |
| Demo production build | PASS | `npm run build`, Vite 6.4.6 |
| Live-mode production build | PASS | `VITE_API_MODE=live npm run build` |
| Five unit tests | PASS (5 passed, 0 failed) | `npm test` with Node test runner |
| Dashboard counts | PASS | Rendered bundled React in a DOM simulator; actual counters 7 / 3 / 1 / 1 |
| Review tabs and preview request | PASS | Opened synthetic INV-102; all tabs rendered; source PDF produced a Blob iframe URL |
| Resolve issue and audit | PASS | Toggled demo issue; audit recorded ISSUE RESOLVED |
| Search and status filtering | PASS | Northwind search returned 2 records; duplicate status filter returned 1 |
| Upload validation | PASS | Rejected a .txt file |
| Demo upload | PASS | Selected synthetic PDF, received UPLOADED feedback, opened local preview; total invoice count increased to 8 |
| Live API contract | PASS | Standalone mock HTTP server received expected GET and PATCH endpoints, multipart field file, generated boundary and PDF bytes; displayed 201 NEEDS_REVIEW feedback |
| Live API failure | PASS | Mock HTTP 404 displayed error and no synthetic fallback |
| Native browser screenshot / embedded PDF rendering | NOT VERIFIED | Attempted Chromium launch but the browser binary was unavailable |
| User's actual Spring Boot API + MySQL + AI | NOT VERIFIED | User's local backend was not accessible here; live tests used an HTTP stub |

The DOM smoke checks were executed with a temporary jsdom setup; the included automated test suite is the five dependency-free Node helper tests. Browser-specific layout and native PDF page fragment navigation require a local browser check.

## Seven synthetic frontend review fixtures

These files and UI records are mock data, not actual AI extraction results. Their displayed fields and statuses are intentionally controlled for testing. This does not replace the challenge's requirement to run at least five real synthetic invoice extraction tests (including messy invoices) against the Spring Boot/AI pipeline.

- demo-101.pdf — ready for approval
- demo-102.pdf — printed grand total 1,300 GBP vs expected 1,180 GBP
- demo-103.pdf — matching vendor and invoice number, case-varied
- demo-104.pdf — extracted, not yet verified
- demo-105.pdf — processing
- demo-106.pdf — illustrative AI failure
- demo-107.pdf — uploaded only

Record the real model output, source comparison and discrepancies separately in your main repository verification log.
