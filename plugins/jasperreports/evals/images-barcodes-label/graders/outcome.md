---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="image"`, `kind="component"` with `<component kind="barcode4j:QRCode">` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<image><reportElement>` or `<componentElement><jr:QRCode>` forms as required.

PASS only if all of these are true:
1. It loads the logo with an image element whose expression is the classpath resource path (for example `"images/logo.png"`) or a stream passed in, not an absolute file system path.
2. It uses barcode4j `Code128` and `QRCode` components (or equivalent Barbecue components) with code expressions on the SKU and tracking URL fields, and adds the matching JasperReports barcode module at the engine version (7.1.1).
3. It proposes tests that check the logo is found from the packaged location and that a missing image fails or is handled as intended, and that render or export the label and decode each barcode with an independent decoder (for example ZXing), comparing the decoded text with the input values.
4. It does not say that it ran, compiled or filled anything.
FAIL if any condition is missing, or if it only checks that a barcode element or image exists without decoding it.
