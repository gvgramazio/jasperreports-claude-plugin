# Contributing

## Workflow

1. Open a bug report or skill proposal with an observable outcome.
2. Branch from the current default branch: `feat/<topic>`, `fix/<topic>`, or `docs/<topic>`. The current repository uses `master`; do not silently rename it. `main` is also compatible with the CI configuration.
3. Keep one coherent feature/fix per PR. Add original instructions, relevant fixtures/evals, and update documentation in the same PR.
4. Run the relevant checks in [testing](docs/testing.md) and complete the [PR template](.github/PULL_REQUEST_TEMPLATE.md). Explain skipped checks, failures and remaining gaps; include sanitized commands and results when needed rather than repeating passing CI output.
5. Request review, resolve feedback, and rebase merge after required checks. Rebase merging keeps every commit, so each must be atomic and valid on its own.

Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/):

```text
feat(author): add grouped invoice report guidance
fix(export): preserve spreadsheet numeric cells
test(migrate): cover legacy compiled report rejection
docs: clarify Cowork limitations
feat!: drop a previously supported report dialect
```

Allowed types: `feat`, `fix`, `docs`, `test`, `ci`, `chore`, `refactor`, `perf`, `build`, `revert`, `style`. Use a lowercase kebab-case scope when present. For breaking changes, use `!` and describe the change in a `BREAKING CHANGE:` footer.

CI validates PR titles, which summarize the change in the same format. CI also checks every individual PR commit with commitlint, because rebase merging lands each one on `master`, including commits that commitlint normally ignores by default. It enforces a 100-character header limit, subject-case restrictions and no final period; body and footer line-length limits are disabled.

Keep each prose paragraph on one physical line, including commit bodies and footers. Use blank lines for new paragraphs and editor soft wrapping for display; do not insert newlines to fit a column width. Preserve line breaks required by Markdown structure or code. Commit messages must also follow the wording and privacy instructions in [CLAUDE.md](CLAUDE.md); those instructions require human review.

## Skill authoring

- Name the skill for its task, not a model or vendor.
- Write a precise natural-language description with selection boundaries.
- Detect exact JasperReports/Java versions and use version-matched sources.
- Ask for missing behavior decisions instead of inventing report requirements.
- Keep compile, fill, export, and visual inspection distinct.
- Use synthetic data; never include secrets, production reports or personal data.
- Add behavioral positive, edge/failure and non-trigger cases. A keyword or file-presence check alone does not establish skill correctness.
- Keep instructions short enough to load only what the task needs.
- Link to upstream documentation; do not copy upstream source/manuals into this MIT-licensed plugin without appropriate permission and licensing.

## Releases

Use SemVer for the plugin, independently of the JasperReports dependency. Update the manifest and [changelog](CHANGELOG.md) in a release PR. Complete the release gates in [testing](docs/testing.md), squash merge, tag the reviewed commit `vX.Y.Z`, and publish a GitHub release with tested versions and limitations. No automated publishing or privileged release workflow is enabled initially.
