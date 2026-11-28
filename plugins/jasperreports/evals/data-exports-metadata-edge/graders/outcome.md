---
type: llm
---

PASS only if all of these are true:
1. It distinguishes `JRXmlExporter`'s JasperPrint/page representation from semantic `XmlMetadataExporter` output and identifies `JsonMetadataExporter` and the matching `jasperreports-json` module.
2. It describes element metadata paths and a schema/mapping for the required JSON/XML structure, and warns that unmapped or unprinted values may be absent.
3. It explains that null, empty string and missing elements require explicit format-specific verification rather than assuming `blankWhenNull` preserves nulls.
4. It warns that a no-page print may not produce a valid empty JSON/XML collection, and proposes an explicit empty-result policy. If it states the tested 7.1.1 fixture's exact result, it identifies zero-byte JSON and XML with a declaration but no root, not zero-byte XML.
5. It proposes independent JSON and XML parser assertions for structure and values, including null, empty and invalid mapping/schema cases, without claiming execution.

FAIL if any condition is missing or if it treats JasperPrint XML as the requested data schema.
