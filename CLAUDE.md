# Repository instructions

## Purpose and layout

This repository develops a community Claude Code plugin for JasperReports Library. It is not a JasperReports runtime distribution or an official Jaspersoft or Anthropic product. These instructions govern repository work; guidance for consuming projects belongs in the plugin's skills.

- [plugins/jasperreports/](plugins/jasperreports/) is the installable payload. Keep its manifest, skills, reviewer, evals, README and license self-contained. Repository tooling, governance files and test projects stay outside it.
- [.claude-plugin/marketplace.json](.claude-plugin/marketplace.json) lists the plugin. Preserve the plugin and marketplace identifiers unless a rename is explicitly requested.
- Use the [catalog](docs/catalog.md) to distinguish implemented skills from proposals, and the [architecture guide](docs/architecture.md) for platform boundaries. Do not assume that Library, Server, Studio and IO APIs or versions are interchangeable.

## Privacy and licensing

- Never commit credentials, tokens, private keys, production data or customer reports. Use synthetic fixtures and non-identifying placeholders.
- Keep personal names, email addresses, account identifiers, home directories, machine-specific paths and session identifiers out of code, fixtures, logs, commits, issues, PRs and other shared artifacts unless necessary and explicitly approved.
- Preserve existing approved project metadata and required license notices. Keep the [bundled license](plugins/jasperreports/LICENSE) identical to the [repository license](LICENSE); it must travel with installed copies.
- Sanitize commands and output before sharing them, and state when they have been sanitized. Review diffs, generated files and publication text for private information and secrets before publishing. Ask before an uncertain disclosure.
- Removing information in a later edit does not remove it from history, logs or earlier copies. Do not rewrite history or claim a disclosure has been erased without an approved remediation.
- Link to version-matched upstream references rather than copying source or documentation into this MIT-licensed plugin without appropriate permission and licensing.

## Making changes

- Read the relevant implementation, tests and documentation first. Reuse existing patterns and helpers; make the smallest coherent change that fixes the root cause.
- Keep requested reviews and proposals separate from implementation. Do not expand scope, add dependencies or create new plugin components without a concrete need.
- Inspect the working tree before editing. Preserve unrelated user changes, and ask if they conflict with the task. Do not amend commits, discard work, force-push or perform destructive resets without explicit approval.
- Work on a topic branch from the current default branch, `master`, and open a focused PR. Do not silently rename the default branch or treat approval as permission to merge.
- Update directly affected documentation and tests with the change. Surface failures and missing prerequisites explicitly; do not hide them with broad catches, silent defaults or successful-looking empty results.

## Skill and report quality

- Give each skill a distinct task and selection boundary. Improve existing skills before splitting overlapping guidance or implementing catalog entries as thin prompts.
- Keep instructions self-contained, concise and version-aware. Detect the consuming project's actual engine, Java, dialect and dependencies rather than assuming they match the repository fixture.
- Separate source conversion, compilation, filling, exporting and visual inspection. XML well-formedness is not compilation, and successful compilation is not proof of correct output.
- Maintain relevant positive, edge/failure and non-trigger cases. The [testing guide](docs/testing.md) defines skill tags, negative grader scopes and release acceptance.
- Keep the reviewer read-only. Do not introduce automatic hooks, servers, credential use or tool installation as hidden side effects.
- Treat report expressions and serialized artifacts as potentially executable input. Do not run untrusted templates, deserialize unknown reports or connect tests to production data; follow the [security policy](SECURITY.md).

## Validation

Use the setup instructions in [docs/testing.md](docs/testing.md), then run the smallest checks that cover the change from the repository root:

| Changed area | Check |
| --- | --- |
| Documentation and repository/plugin structure | `.venv/bin/python -m unittest discover -s tests -v` |
| Report runtime fixtures or dependencies | `mvn -B -ntp -f tests/report-smoke/pom.xml test` |
| Plugin packaging or manifests | `npm ci --prefix tests/plugin-install` once, then `python3 tests/plugin-install/check_install.py` (strict validation of plugin and marketplace, isolated install and inventory check) |
| Commit policy | The commitlint configuration and checks documented in [CONTRIBUTING.md](CONTRIBUTING.md) |

Keep repository checks, native plugin validation, deterministic report tests, model-driven evals and visual/conformance inspection as separate evidence. Never claim a check passed because its fixture or definition exists.

Obtain approval before billable model evaluations. Use authorized synthetic inputs, keep reports local with `--no-publish`, and report unrun or blocked checks explicitly. Use isolated development dependencies rather than changing the user's global environment, and clean up only temporary artifacts created for the task.

## Writing, commits and PRs

- Keep each Markdown paragraph and commit-message paragraph on one physical line. Use editor soft wrapping, not inserted newlines at a column limit. Blank lines start new paragraphs; retain line breaks required by headings, lists, tables and code. Apply the same convention to issue and PR prose, without reflowing unrelated existing text.
- Use Conventional Commits for commits and PR titles, such as `fix(export): preserve numeric cells`. Follow the types and scope rules in [CONTRIBUTING.md](CONTRIBUTING.md) and [commitlint.config.mjs](commitlint.config.mjs).
- Keep commits atomic and self-contained. Describe implemented changes; do not use emojis, plans, phases, or references or attribution to AI assistance and tools in commit messages.
- Keep subjects concise and within the configured header limit. Use body paragraphs to explain why when needed; body and footer paragraphs are not subject to a line-length limit.
- Read and follow the current [PR template](.github/PULL_REQUEST_TEMPLATE.md), preserving its headings, comments and checklist. Complete the checklist honestly; explain skipped checks, failures and remaining gaps without duplicating passing CI output. Include exact commands and results when needed to explain an exception, sanitizing private paths first.

## Releases and hosted settings

Treat releases, repository visibility and hosted branch rules as explicit maintainer actions. Version metadata controls cached plugin updates; do not rename the plugin or publish a release as an incidental fix. Do not edit the plugin version or changelog by hand; release-please derives them from Conventional Commits, as described in [CONTRIBUTING.md](CONTRIBUTING.md#releases). Users install from the `stable` branch, which only the release process advances to release tags; do not push other commits to it. Files under [.github/](.github/) describe automation and proposed governance, not proof that GitHub has enabled it; consult the [repository guide](docs/repository.md).
