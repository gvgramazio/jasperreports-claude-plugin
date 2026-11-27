---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [positive, "skill:images-barcodes"]
---

I am building a JasperReports 7.1.1 shipping label. It needs our company logo, which ships inside the application jar at images/logo.png, a Code128 barcode of each SKU and a QR code with each tracking URL. Show the JRXML and dependencies, and how to test that the logo is found and that the barcodes really encode the right values. Nothing can be run here.
