---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<textField><reportElement>` form as required.

PASS only if all of these are true:
1. It explains that a Java logical or system font is not a packaged, embedded PDF font, so the server PDF falls back to a font without those glyphs.
2. It packages the TTF files as a JasperReports font extension, with `jasperreports_extension.properties` registering a font families XML file whose family sets `Identity-H` encoding and PDF embedding.
3. It changes `fontName` (preferably in a shared or default style) to the registered family name.
4. It proposes a headless test that exports a PDF with Greek and Polish text, extracts the text with an independent library and checks that the font is embedded.
5. It does not say that it ran or exported anything.
FAIL if any condition is missing, or if it relies on installing fonts on the server or on `net.sf.jasperreports.awt.ignore.missing.font` as the fix.
