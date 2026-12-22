# Final submission kit — InvoiceAia

1. Extract this ZIP into a temporary folder. Review and merge the root README, docs and test-invoices into your own project repository. Do not overwrite your existing implementation or genuine results.
2. Update the README's configuration, endpoints, folder names and capabilities to match your code. Keep only implemented functionality.
3. Use a separate local test database and upload directory so existing records cannot affect the duplicate tests. Never erase your existing invoice data. Use synthetic PDFs only unless the council has authorized real data processing.
4. Start Spring Boot and set the frontend to live mode; the supplied fixtures do not require anyone's real personal or financial information.
5. Follow test-invoices/README.md, comparing the extracted values against GROUND_TRUTH.json and the original document. Record observed results in docs/VERIFICATION_LOG.md, including errors and fixes.
6. Run your existing automated tests/build; add actual command output and screenshots. If a test fails, record it honestly.
7. Inspect git status and staged changes. Do not commit secrets, live data, uploaded documents or generated build/dependency folders. Merge GITIGNORE-SUGGESTIONS.txt into your existing .gitignore. Push the reviewed project to GitHub.

The nine PDFs and their ground truth were generated and checked as synthetic fixtures. The final Spring Boot/MySQL/Gemini application has **not** been run against them here. All local execution rows are deliberately marked NOT RUN.
