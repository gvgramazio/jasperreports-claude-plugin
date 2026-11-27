---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It advises against using `net.sf.jasperreports.awt.ignore.missing.font` as the fix, because it hides the error and fills with a fallback font that can change metrics or lose glyphs.
2. It makes "Corporate Sans" available through a font extension packaged with the application (font files, a font families XML file and `jasperreports_extension.properties`), with PDF embedding enabled.
3. It proposes tests that fill and export in the container or a headless test, check that the PDF uses the embedded font and that a missing font still fails.
4. It does not say that it ran or filled anything.
FAIL if any condition is missing.
