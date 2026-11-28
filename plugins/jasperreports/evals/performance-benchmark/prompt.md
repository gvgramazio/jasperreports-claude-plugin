---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Skill]
tags: [positive, "skill:performance"]
---

Our Java 17 service runs JasperReports 7.1.1. A fixed synthetic report is
slow and approaches the container heap limit. Propose a reproducible
before/after benchmark for compile, fill, PDF export, peak heap, and
temporary storage. Explain when to try a virtualizer, how to verify the output
is unchanged, and how to prove cleanup on both success and failure. Guidance
only; no benchmark was run.
