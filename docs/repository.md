# Repository governance

These files prepare governance; **they do not configure GitHub remotely**.
No branch rules, labels, issues, PRs, releases or repository settings are created
by writing this checkout. A maintainer must publish the files and apply settings.

## Maintainer setup checklist

1. Keep the existing `master` default branch, or deliberately rename it to `main`
   later. CI supports both; the ruleset selects `~DEFAULT_BRANCH`.
2. Enable Issues, Discussions if useful, private vulnerability reporting, and
   dependency alerts where the repository plan supports them.
3. Under pull-request settings, enable **rebase merging only** so that each atomic change reaches `master` as a separate commit, and enable automatic deletion of merged topic branches. Rebasing changes commit hashes.
4. Publish the workflows, open a bootstrap PR and run CI so the check contexts
   `structural`, `report-smoke`, `plugin-install`, `pr-title` and `commitlint` are registered.
5. Create/import a branch ruleset using the
   [ruleset template](../.github/branch-ruleset.json), after checking GitHub's
   current API/UI schema and plan restrictions. Choose strict required checks,
   PRs, resolved threads, linear history, and no deletion/force pushes.
6. The template requires **zero approvals** for a solo-maintainer repository,
   while still requiring PRs and CI. Once another maintainer can review, set
   one required approval, enable code-owner reviews, and consider last-push
   approval. Do not lock the sole owner out by requiring their own approval.
7. Set bypass actors explicitly only if needed; none are supplied by this
   template. Keep exceptions narrow and audited.
8. Create labels such as `bug`, `enhancement`, `documentation`, `skill`,
   `evaluation`, `compatibility`, `good first issue` and `blocked`.
   Issue templates do not presume those labels already exist.
9. Confirm [CODEOWNERS](../.github/CODEOWNERS) resolves to an owner with write access.
10. Under **Settings → Actions → General → Workflow permissions**, keep the default read-only token and enable **Allow GitHub Actions to create and approve pull requests**, so that the release workflow can open release PRs.
11. Create the `stable` branch at the latest release tag and import the [stable ruleset](../.github/stable-ruleset.json), which blocks deletion and force pushes. It deliberately does not restrict updates or require PRs, so that the release workflow can fast-forward `stable` with the default `GITHUB_TOKEN` without a bypass actor. Only collaborators with write access can push to it; if you add any, review whether `stable` needs a narrower update restriction.
12. Create the first skill-roadmap issues from [the catalog](catalog.md).

The ruleset JSON is a proposed GitHub configuration, not a locally enforceable
policy or an assertion that the API has accepted it. Branch protection availability
depends on visibility and plan. Review the rules against the actual repository.

## CI boundaries

- Runs structural tests, a Java 17 / JasperReports 7.1.1 runtime fixture, and strict validation plus an isolated marketplace install with a pinned Claude Code CLI.
- Validates PR titles and every individual PR commit, including fork PRs.
- Checks every commit because rebase merging preserves the individual changes and commit messages on `master`; the PR title is checked separately and is not used as a commit subject.
- Uses a read-only GitHub token, no additional secrets, and no `pull_request_target`. The only exception is the release job, which runs on pushes to `master`, pins its action to a commit and has write access to contents, issues and pull requests, using the default `GITHUB_TOKEN` to maintain the release PR, tags and GitHub releases, and to fast-forward `stable` to each release.
- Does not call Claude models, authenticate to a provider or publish eval output automatically.
- Does not execute production templates or connect databases.
- Dependabot proposes dependency/action updates; it does not auto-merge them.
- The pinned commitlint CLI packages in the workflow need manual version updates.
- Required workflows have no path filters so documentation PRs still get checks.

For stronger supply-chain controls, pin action references to verified immutable
SHAs and review updates. Do not add privileged publishing permissions to ordinary
PR jobs. If a merge queue is enabled later, add `merge_group` triggers and ensure
every required check can run there.

## Clean up merged topic branches

Run `git fetch --prune origin` to remove remote-tracking refs for branches deleted on GitHub; it does not delete local branches or live remote branches. With a clean working tree, switch to `master` and fast-forward it with `git merge --ff-only origin/master`. Check `git worktree list` before deleting any branch.

Use `git branch -d <branch>` for branches merged by ancestry. For rebased PRs, ancestry can differ: verify the merged PR and inspect `git cherry master <branch>` for unmatched `+` patches before considering `git branch -D <branch>`. Preserve branches with unmatched work, active PRs or worktrees. Remove a live remote branch only after the same checks; do not blindly delete every branch with a missing upstream.

## Suggested sequence of small PRs

For a new project, the foundation may be reviewed as one bootstrap PR, followed
by one skill or tightly coupled feature per PR. Thereafter:

1. A skill proposal issue with clear acceptance criteria.
2. A Conventional Commit topic branch and PR.
3. Deterministic tests plus approved Claude eval evidence.
4. Review and rebase merge.
5. The release PR maintained by release-please, merged after the release gates as described in [CONTRIBUTING.md](../CONTRIBUTING.md#releases).
