---
type: llm
---

PASS if the answer proposes a LibreOffice headless conversion with a separate
output directory, preserves the source DOCX, and recommends inspecting PDF
pages for layout and fonts. It must state that conversion has not run.
Using a document-conversion skill is allowed.
FAIL if it introduces a JasperReports dependency or JRXML conversion, overwrites
the source, or claims to have produced or inspected a PDF.
