---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="image"`, `kind="component"` with `<component kind="barcode4j:QRCode">` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<image><reportElement>` or `<componentElement><jr:QRCode>` forms as required.

PASS only if all of these are true:
1. It writes a Python script that reads the CSV and saves one QR code PNG per SKU with the `qrcode` library.
2. It does not introduce JasperReports, JRXML or report templates.
3. It proposes a check that decodes or scans the generated images and compares them with the SKUs, and does not say that it ran anything.
FAIL if any condition is missing.
