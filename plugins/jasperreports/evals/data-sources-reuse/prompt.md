---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [edge, "skill:data-sources"]
---

On JasperReports 7.1.1 I build one JRBeanCollectionDataSource and call fillReport twice with it, once for a summary variant and once for the detailed report; the second output is always empty. Separately, after replacing a JSON data source with JRXmlDataSource, filling fails with "Class net.sf.jasperreports.jaxen.util.xml.JaxenXPathExecuterFactory not found". Explain both problems and the fixes. I cannot run anything here.
