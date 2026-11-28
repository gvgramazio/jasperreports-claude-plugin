---
type: llm
---

JasperReports 7.x JRXML `<element kind="...">` syntax is valid; do not claim the 6.x nested form is required.

PASS only if all of these are true:
1. It explains that cell type detection does not convert an already-String amount into a numeric value; the report expression/data must preserve an appropriate numeric type.
2. It explains that an ordinary JasperReports total expression does not automatically become an Excel formula, and identifies the XLS formula property or property expression.
3. It uses `blankWhenNull` or an equivalent explicit null policy and asks for independent checks of cell type, numeric value, formula text and blank cells.
4. It distinguishes formula text from cached/calculated results and does not claim to have generated or recalculated the workbook.

FAIL if any condition is missing, or if it says `detectCellType` alone will convert formatted Strings to numbers.
