---
type: llm
---

JasperReports 7.x JRXML is valid with `<element kind="...">` elements, such as `kind="chart"` with `chartType="bar"` or `kind="textField"`, and with attributes written directly on `element`; do not treat the 6.x `<barChart><chart><reportElement>` form as required.

PASS only if all of these are true:
1. It explains that a category dataset keeps one value per series and category, so repeated rows for the same pair replace earlier values instead of adding to them.
2. It aggregates per region and quarter, by pre-aggregating in the query or by sorting, grouping per pair with a summed variable and using `incrementType="Group"` with that group on the dataset.
3. It proposes tests with duplicated region and quarter rows that assert each chart value and that the chart values add up to the printed total, reading the dataset (for example through a chart customizer) rather than only looking at the image.
4. It does not say that it ran or filled anything.
FAIL if any condition is missing.
