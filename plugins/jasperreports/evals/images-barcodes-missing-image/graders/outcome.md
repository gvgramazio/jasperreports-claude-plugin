---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="image"`, `kind="component"` with `<component kind="barcode4j:QRCode">` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<image><reportElement>` or `<componentElement><jr:QRCode>` forms as required.

PASS only if all of these are true:
1. It explains that the logo path is resolved as a resource that is present in the IDE but missing from the deployed classpath or packaging, and fixes the packaging or passes the image explicitly rather than hardcoding an absolute path.
2. It says `onErrorType="Blank"` would hide the packaging bug and should only be used where a missing image is acceptable.
3. It explains that the EAN-13 values have a wrong check digit, and fixes or validates the data before the fill (for example by passing 12 digits so the check digit is computed), or deliberately handles the failing rows, rather than relying on an expression-level try.
4. It proposes tests with the packaged application or an equivalent classpath, a missing image, valid and invalid EAN-13 values, and decoding of a rendered barcode, and does not say that it ran anything.
FAIL if any condition is missing.
