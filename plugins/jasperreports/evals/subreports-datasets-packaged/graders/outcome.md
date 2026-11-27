---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="subreport"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<subreport><reportElement>` form as required.

PASS only if all of these are true:
1. It replaces the source-tree path with a classpath-relative resource name such as `reports/invoice-lines.jasper`, or passes a compiled `JasperReport` as a parameter.
2. It makes sure the compiled `.jasper` (or a startup compile of the `.jrxml`) is packaged and loaded once, not compiled per record.
3. It returns the line total with a `returnValue` from a subreport variable to a parent variable, and prints it with `evaluationTime="Band"` in the same band.
4. It proposes tests that load the subreport from a packaged JAR or the classpath, check an explicit failure for a missing subreport and assert the returned totals.
5. It does not say that it ran, filled or packaged anything.
FAIL if any condition is missing, or if it hard-codes an absolute file system path.
