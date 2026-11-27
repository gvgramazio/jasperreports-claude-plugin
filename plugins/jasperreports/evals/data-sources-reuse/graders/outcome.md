---
type: llm
---

PASS only if all of these are true:
1. It says the second fill is empty because the first fill consumed the same data source instance.
2. It recommends creating a new data source instance for each fill. Also mentioning `moveFirst()` or reusing a filled `JasperPrint` is acceptable.
3. It recommends adding the `jasperreports-jaxen` dependency at version 7.1.1.
4. It does not say that it ran, filled or tested anything.
FAIL if any condition is missing, or if it blames the bean getters or the report layout for the empty output.
