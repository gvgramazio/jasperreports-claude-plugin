---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:subreports-datasets"]
---

In my JasperReports 7.1.1 customer report, each customer row has a subreport for its orders. Only the first customer shows orders; every later customer's subreport is empty. In Java I create one JRBeanCollectionDataSource of all orders and pass it as the OrdersDS parameter, and the subreport uses $P{OrdersDS} as its data source expression. Explain the cause, the fix and the tests. Nothing can be run here.
