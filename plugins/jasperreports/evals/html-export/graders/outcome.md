---
type: llm
---

PASS only if all of these are true:
1. It identifies `HtmlResourceHandler` output paths and resource bytes as separate responsibilities, and explains that emitted URLs must resolve from the actual served HTML route.
2. It proposes testing both a valid image request and a missing resource/404 in a browser or controlled delivery route.
3. It describes the JasperReports 7.0.8+ `net.sf.jasperreports.export.html.href.filter.enabled` property and `net.sf.jasperreports.export.html.href.allow.pattern.<name>` full-URL regex allow patterns, with a permitted and rejected hyperlink test.
4. It explicitly says the exporter hyperlink filter is not a general HTML sanitizer or server-side network control.
5. It does not claim that output or browser behavior was tested.

FAIL if any condition is missing, if it suggests returning a local filesystem path as a browser resource URL, or if it claims the filter secures arbitrary HTML.
