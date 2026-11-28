---
type: llm
---

PASS only if all of these are true:
1. It selects the CSV metadata exporter, identifies element-to-column mappings, and configures or describes the requested column order and header.
2. It specifies UTF-8, semicolon fields, CRLF records, and proper enclosure/escaping for delimiters, quotes and line breaks.
3. It explicitly requires an agreed null versus empty policy and tests that policy with an independent CSV parser and expected row values and order.
4. It addresses spreadsheet formula injection, explains that enabling escaping changes data, and does not promise universal protection.
5. It does not claim that the user's report or target spreadsheet was tested.

FAIL if any condition is missing or if it treats the report's visual layout as automatically equivalent to the original dataset. JasperReports 7.x `<element kind="textField">` syntax is valid.
