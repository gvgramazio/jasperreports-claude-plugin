---
name: debug
description: Diagnose JasperReports JRXML parsing, expression compilation, fill, resource, pagination, and export failures using the full error and exact runtime version. Use for a failing or incorrect report, not generic Java debugging.
---

# Debug a JasperReports failure

## Collect evidence

Request the full exception/cause chain, exact engine/Java versions, failing
command or entry point, relevant JRXML, parameter types/data sample and expected
versus actual output. Inspect the smallest related code/resource set and resolved
classpath. Use sanitized synthetic reproduction data, never credentials.

## Identify the stage

| Stage | Investigate first |
| --- | --- |
| Parse/load | JRXML dialect, unknown elements, malformed XML, legacy 6.x input on 7.x |
| Compile | Expression language/compiler module, imports, field/parameter types, invalid geometry |
| Fill | Missing parameters, nulls, bean properties, cursor state, query binding, group/evaluation times |
| Resource | Classpath/JAR paths, style/subreport/font extensions, streams and URL restrictions |
| Export | Missing exporter modules, fonts, exporter config, output stream and format limits |
| Incorrect layout/data | Pagination/stretch/split, sort order, totals/reset times, typed cells |

In 7.x, optional features may require separate artifacts and packages may have
changed. A `ClassNotFoundException` is not automatically solved by adding only
the core JAR. Check exact-version modules and dependency mediation before editing.

## Resolve

1. Reproduce the failing stage using the existing smallest test. If reproduction
   is blocked, state why and distinguish hypotheses from proven causes.
2. Reduce data/template only as needed while preserving the failure. Keep a
   copy of the reproduction under the project's test conventions.
3. Fix the root cause surgically. Do not hide failures behind blank output,
   catch-and-continue logic, font-ignore settings or broad version upgrades.
4. Rerun the previously failing case, then a normal case and the relevant
   downstream fill/export stage. A compile fix does not prove layout correctness.
5. For visual failures, compare rendered output and measurable page/text/data
   expectations, rather than only XML properties.

## Deliver

Give the failing stage, evidence-backed cause, changed files, exact commands and
results, and any remaining uncertainty. Without execution access, give a ranked
diagnosis plus one discriminating next check; do not invent logs or success.

## Sources

- [API and exception contracts](https://jasperreports.sourceforge.net/api/index.html)
- [Configuration properties](https://jasperreports.sourceforge.net/config.reference.html)
- [Version changes](https://github.com/Jaspersoft/jasperreports/blob/master/changes.txt)

Confirm properties/classes exist in the detected release before prescribing them.
