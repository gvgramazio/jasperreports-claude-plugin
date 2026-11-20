---
name: migrate
description: Plan and validate JasperReports version upgrades, especially 6.x to 7.x JRXML/JRTX conversion, recompilation, changed packages, and optional modules. Use for compatibility migration, not routine report editing.
---

# Migrate JasperReports safely

## Inventory and decisions

Identify exact source/target engine and Java versions; build/deployment versions;
JRXML/JRTX and compiled `.jasper` resources; expression languages; exporter,
font, chart and other extensions; and any separate Studio/Server/IO constraints.
Ask for the target version, compatibility obligations and rollback requirements.
Do not choose a major upgrade or rewrite all reports without approval.

## 6.x to 7.x boundary

- Version 7 changed compiled report serialization compatibility. Recompile
  source reports for the target engine; do not reuse 6.x `.jasper` files.
- The XML loader changed from Digester-based parsing to Jackson XML. Legacy
  6.x JRXML/JRTX is not directly loadable by the 7.x library alone.
- Use a supported conversion workflow, such as Jaspersoft Studio 7+ with the
  appropriate compatibility settings. Do not describe recompilation, changing
  a namespace, or regex tag replacement as a sufficient source conversion.
  Check tools explicitly supported by the exact target release.
- Optional functionality moved into modules and some packages changed.
  Resolve exporter/compiler/extension dependencies at aligned versions.
- Charts may change semantics/rendering; 3D effects were removed in the 7.0
  chart dependency transition. Include affected charts in visual regression.

## Workflow

1. Record baseline compile/fill/export behavior, data assertions, fonts and
   representative visual output with the source runtime.
2. Work on an approved branch. Preserve source templates and a reversible
   conversion/dependency-change record. Upgrade a representative report first.
3. Convert JRXML/JRTX through a supported path. Update affected Java imports,
   modules, extension registrations and packaging together.
4. Recompile all affected sources including subreports using the target engine.
   Remove stale generated artifacts only from known build-output locations.
5. Fill with synthetic normal/empty/null/long data, export every required format,
   and compare totals, page counts, cell types, fonts, charts and resources.
6. Test the deployed/package classpath, not only the development IDE. Document
   intended differences and rollback; do not call migration complete on compile
   success alone.

For minor upgrades, consult the exact intervening release notes too. Do not
assume all 7.x artifacts/configuration or community/professional features match.
Never deserialize untrusted reports to discover their version.

## Deliver

Provide source/target versions, compatibility matrix, approved conversion method,
affected resources/dependencies, exact test commands/results, intended differences
and rollback plan. If conversion tooling is unavailable, stop that stage with a
clear prerequisite rather than silently producing unverified replacements.

## Sources

- [Official compatibility changes](https://github.com/Jaspersoft/jasperreports/blob/master/changes.txt)
- [Jaspersoft Studio documentation](https://community.jaspersoft.com/documentation/)
- [Target-version samples and modules](https://github.com/Jaspersoft/jasperreports)
