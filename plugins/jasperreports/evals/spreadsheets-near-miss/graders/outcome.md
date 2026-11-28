---
type: llm
---

This is a PDF-only request and a non-trigger for the spreadsheets skill. Using `jasperreports:pdf` or another appropriate PDF/font skill is allowed.

PASS only if all of these are true:
1. It focuses on PDF font embedding, searchable Greek text and PDF verification.
2. It does not give workbook-specific cell or sheet configuration.
FAIL if it treats this request as spreadsheet export.
