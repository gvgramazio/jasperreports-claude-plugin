---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:images-barcodes"]
---

Our JasperReports 7.1.1 product labels work in the IDE, but in the deployed application the fill fails with "Byte data not found at: images/logo.png." Some rows also fail with "Checksum is bad (2). Expected: 1" from an EAN-13 barcode, which aborts the whole batch. A colleague suggests setting onErrorType="Blank" on the logo and wrapping the barcode value in a try. Explain the causes, the right fixes and how to test them. Nothing can be run here.
