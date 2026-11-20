# Security policy

This is an instruction plugin, not a sandbox or a supported JasperReports engine
distribution. Use supported, patched engine dependencies in your application.

Treat JRXML expressions, scriptlets, queries, resource URLs, serialized reports,
and external styles/assets as potentially executable or unsafe input. Do not
compile/fill untrusted templates in a process with production credentials.
Do not load untrusted `.jasper` or `.jrprint` files. Synthetic fixtures only
should be used in this repository's tests and Claude evals.

Do not post secrets, customer reports, database dumps, or exploit details in a
public issue. For a suspected vulnerability, use the repository's GitHub
**Security > Report a vulnerability** feature if private reporting has been
enabled. If it is unavailable, contact the maintainer privately before sharing
sensitive details. Enabling private reporting is a maintainer action described
in [repository setup](docs/repository.md).

No automatic hooks, MCP servers, credential prompts, or model calls run when
this initial plugin is loaded. Running Claude evals does make model calls and
uses the configured provider; obtain authorization before evaluating private data.
