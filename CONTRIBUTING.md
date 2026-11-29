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

Users install from the `stable` branch by adding the marketplace as `gvgramazio/jasperreports-claude-plugin#stable`; `master` is the implicit latest channel and may contain unreleased changes. Claude Code reads both the catalog and the plugin files from the ref the user added, so `stable` must only ever point at a release tag. Catalog changes in [`marketplace.json`](.claude-plugin/marketplace.json) therefore reach stable users only with the next release.

The plugin uses SemVer, independently of the JasperReports dependency, and its version lives only in `plugins/jasperreports/.claude-plugin/plugin.json`; the marketplace entry sets none. Claude Code compares that version to decide whether an installed copy is stale, so `claude plugin update` ignores new commits until it changes.

The [release workflow](.github/workflows/release.yml) runs release-please on every push to `master`. It opens or updates a release PR titled `chore: release jasperreports <version>` that bumps `plugin.json` and [`.release-please-manifest.json`](.release-please-manifest.json) and adds a [changelog](CHANGELOG.md) entry from the `feat` and `fix` commits since the last release. `feat` bumps the minor version and `fix` the patch version; while the plugin is below 1.0.0, a breaking change also bumps only the minor version. Other commit types are omitted from the changelog and do not trigger a release.

To release:

1. Close and reopen the release PR. It is created with the default `GITHUB_TOKEN`, whose events do not start workflows, so the required checks run only after a maintainer reopens it. Do this again whenever release-please updates the PR.
2. Complete the [release acceptance](docs/testing.md#release-acceptance) gates and record the evidence, the tested JasperReports, Java and Claude Code versions and the known limitations on the PR.
3. Rebase merge the PR. The workflow then tags the merge commit `jasperreports--v<version>`, the format `claude plugin tag` uses and plugin dependency ranges resolve, creates a GitHub prerelease from the changelog entry and fast-forwards `stable` to the tagged commit. Every release, including prereleases, advances `stable`.
4. Add the tested versions and limitations to the GitHub release notes. Check that `stable` points at the new tag, and that `claude plugin update jasperreports@jasperreports-tools` picks up the new version in a profile that added the marketplace with `#stable` and has the previous release installed; a profile that added it without `#stable` tests `master` instead.

If the workflow cannot advance `stable`, fast-forward it manually with `git push origin 'jasperreports--v<version>^{commit}:refs/heads/stable'`. The [stable ruleset](.github/stable-ruleset.json) rejects force pushes and deletion, so `stable` can only move forward along `master`.

Releases are marked as prereleases until a release passes the full acceptance gate; then set `prerelease` to `false` in [release-please-config.json](release-please-config.json). To force a version, such as 1.0.0, add a `Release-As: <version>` footer to a commit.
