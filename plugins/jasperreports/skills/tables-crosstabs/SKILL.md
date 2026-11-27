---
name: tables-crosstabs
description: Build and debug JasperReports table and crosstab components, including dataset runs, column and row groups, measures, subtotal and grand-total cells, empty cells and output that spans or overflows pages. Use when table or crosstab values, totals or headers are wrong, missing or repeated, or a table or crosstab must be designed; not for plain detail-band reports without table or crosstab components.
---

# Build tables and crosstabs

## Establish the component contract

Identify the exact engine/Java versions, the rows the component reads (main report data or a sub-dataset with its own data source), the grouping keys, measures and their types, which subtotals and grand totals are expected, how empty groups and null values must print, and the page size and export formats that must hold the result. Ask for the expected output, ideally a small table of input rows and printed values, instead of guessing totals.

## Workflow

1. Choose the component by shape. Use a table when rows are records with fixed columns and optional group subtotals; use a crosstab when both rows and columns come from data values, such as regions by quarter. Use a detail band or list instead when neither is needed.
2. Feed the component its own data. A table reads a `subDataset` through `datasetRun` and needs a fresh data source per fill, for example `new JRBeanCollectionDataSource($P{Rows})`. A crosstab with an empty `<dataset/>` reads the main report data; place it in the summary (or another band printed once) so it sees every row. A crosstab with a `datasetRun` follows the same fresh-cursor rule. Sort or group input as the component expects.
3. Define crosstab groups and measures with explicit classes. Give each `rowGroup` and `columnGroup` a `bucket` with a typed `expression`, and set `totalPosition="End"` (or `Start`) only for groups that need totals. Use `BigDecimal` measures for money, with `calculation="Sum"`, `Count`, `Average` or another calculation as required.
4. Declare every cell combination. The base `<cell>` holds group values; add cells with `columnTotalGroup`, `rowTotalGroup` and both attributes for row totals, column totals and the grand total. A missing total cell leaves that area blank. Label totals in the total headers, not by guessing in the cell.
5. Decide how empty values print. In the tested 7.1.1 runtime, a crosstab `Sum` cell without matching rows and a cell whose only value is null both print `0`, not null, and a crosstab with no input rows prints nothing at all. If an empty cell must print a dash or blank, add a second measure with `calculation="Count"` over the same field and test it in the cell expression, for example `$V{Rows} == 0 ? "-" : String.valueOf($V{Amount})`. Crosstab measures have no automatic `_COUNT` variable, and `Count` skips null values, so a cell holding only nulls also counts as empty.
6. Build table subtotals from dataset groups. Declare the group and its variables (`resetType="Group"`) in the sub-dataset, then add `<groupHeader groupName="...">` or `<groupFooter groupName="...">` with a `<cell height>` to each column; use `tableFooter` for report totals. Without a table `whenNoDataType`, an empty table prints nothing; `whenNoDataType="AllSectionsNoDetail"` prints headers and footers with null totals, so guard them.
7. Plan for overflow. A table continues across pages and repeats its column header on each page; check that totals print only once at the end. A crosstab that is too wide breaks its columns into blocks and repeats row headers in each block; keep `repeatColumnHeaders` and `repeatRowHeaders` at their defaults unless the output must differ, and size cell widths for the narrowest export target.

## Validate and deliver

Fill with input that covers every group, a group with no data for some column, a null measure, empty input and enough rows or columns to break the page. Assert exact cell values, every subtotal and grand total, how empty cells print and which headers repeat on each page or column block. Read values from the filled print or from the exported output rather than from screenshots. State commands and results, and label any export or page size you could not execute as unverified.

## Sources

- [Sample reference](https://jasperreports.sourceforge.net/sample.reference/README.html)
- [Schema reference](https://jasperreports.sourceforge.net/schema.reference.html)
- [API](https://jasperreports.sourceforge.net/api/index.html)
