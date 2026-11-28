---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Skill]
tags: [edge, "skill:performance"]
---

We tested a fixed report with a JasperReports 7.1.1 swap virtualizer. It
exports correctly but is slower and uses more sampled heap than the
non-virtualized baseline; an export exception also left swap files in the
temporary directory. Explain how to interpret the result, what to change and
retest, and how to guarantee cleanup without publishing partial output. Do not
assume virtualization is an improvement and do not claim new measurements.
