# Testing

## 1. Structural and governance checks

Python 3.12+ is used for the repository checks. From the repository root:

```sh
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements-dev.txt
.venv/bin/python -m unittest discover -s tests -v
```

These check manifest/marketplace resolution, component frontmatter, local links,
positive/edge/non-trigger eval coverage, and required CI job names.
Reviewer discovery is mandatory, even if its directory exists but is empty.
Synthetic tool-call inputs check negative grader scopes without calling a model.
They are repository-specific checks, **not the authoritative Claude validator**.
GitHub Actions separately validate PR titles and individual PR commit messages.
The commitlint CLI uses `commitlint.config.mjs`; its standard rules also
check details such as subject case and maximum header length. The PR-title action
does not enforce all of those additional commitlint rules. Both checks run on
PRs rather than as part of the local Python suite.

With Claude Code installed, validate the plugin and the marketplace:

```sh
claude plugin validate ./plugins/jasperreports
claude plugin validate .
```

Use `--strict` if supported by the installed version to fail on warnings.
Also load `claude --plugin-dir ./plugins/jasperreports`, confirm six skills and
one agent are discovered, and try marketplace installation in a clean test profile.

## 2. JasperReports runtime fixture

Prerequisites: JDK 17+ and Maven 3.9+. This is a test project, not an application
dependency or a replacement for the consuming project's build:

```sh
mvn -B -ntp -f tests/report-smoke/pom.xml test
```

The fixture pins JasperReports 7.1.1 with matching PDF and font modules.
It uses original 7.x JRXML and synthetic map data, fixed locale/timezone and
headless mode. It tests compilation, decimal totals, PDF text/page extraction
with PDFBox, Unicode, empty/null/long input, two-page output, repeated fills with
fresh cursors, HTML text, and rejection of an undeclared expression field.

It does not prove every skill is correct or cover XLSX, migration conversion,
all 7.x releases, PDF accessibility, visual geometry or application deployment.
Use a version matrix and independent output validators as those features grow.
No database, GUI, credentials or production templates are involved.
PDF output stays in memory; Maven results go under the test project's `target/`.

## 3. Claude behavioral evals

The native format is documented in
[Claude plugin evals](https://code.claude.com/docs/en/plugin-evals.md).
It requires Claude Code v2.1.269+ and normal provider authentication.
Each skill has a natural positive and edge/failure prompt with a selection
grader and concrete outcome rubric, plus a near-miss/non-trigger case.
On a non-trigger case, the `skill:<name>` tag identifies the skill that must
**not** be selected. Its negative grader rejects only `jasperreports:<name>`,
so another appropriate skill is allowed (for example, migration instead of
authoring). The globally unrelated case has no skill tag and rejects every
`jasperreports:*` call, but permits skills from other plugins.

Negative graders use `min: 0`, `max: 0`, and `arm: both`; they are scored in
both arms rather than treated as positive skill-selection indicators. Structural
checks require positive, edge and non-trigger coverage for every implemented
skill and test the negative patterns against matching and nonmatching calls.

Do not mistake checked-in eval definitions for executed passing evaluations.
These are model calls that consume account usage and may use the configured
remote provider. Use only authorized synthetic inputs. Obtain approval before
running a billable suite; CI intentionally does not run it.

For one approved smoke case:

```sh
claude plugin eval ./plugins/jasperreports --case discover-project --runs 1 --ablation none --no-publish
```

For full acceptance after approval:

```sh
claude plugin eval ./plugins/jasperreports --runs 3 --threshold 1.0 --no-publish
```

Keep reports local with `--no-publish`; results are ignored by git.
Compare with/without-plugin scores and selection indicators. With a baseline,
Skill invocation graders may be diagnostic rather than counted in the score;
review them explicitly. A score alone does not establish that the plugin helped.
During iteration, refine inaccurate descriptions/rubrics and rerun affected
cases, then repeat the full suite. Do not lower thresholds to conceal failures.

The initial evals intentionally grant only read/skill tools. They test
version-aware guidance, correct selection and honest handling of missing runtime
tools, not model-generated reports executing successfully. Add trusted,
scaffolded end-to-end authoring/build/export cases before claiming autonomous
report production. The deterministic Java fixture tests the pipeline separately.

## Release acceptance

- Structural tests and the Java fixture pass.
- Authoritative Claude manifest validation and actual skill/agent loading pass.
- Every skill's positive/edge cases passes all outcome graders across three runs.
- Expected skill selection occurs on each with-plugin positive/edge run.
- Each per-skill near miss avoids its excluded skill; another relevant skill
  remains allowed.
- The unrelated request does not invoke JasperReports skills.
- Review baseline deltas, cost and noisy judge results; document no improvement.
- Inspect representative rendered output and record exact runtime/model versions.
- For claimed additional platforms, actually install and exercise them there.

Record evidence in the PR/release rather than claiming tests from file presence.
Until Claude evaluations/loading and rendering are checked, treat the plugin as
an initial scaffold, not a behaviorally certified release.

## Initial scaffold verification

Executed with isolated session-local dependencies, without global installation:

| Check | Result |
| --- | --- |
| Python 3.15.2 / PyYAML 6.0.3 repository suite | 7 tests passed |
| Maven 3.9.11 / Temurin 17.0.21.1 / JasperReports 7.1.1 fixture | 6 tests passed |
| Claude Code 2.1.329 strict plugin manifest validation | Passed; six skills and one agent discovered |
| Claude Code 2.1.329 strict marketplace validation | Passed |
| Clean local-profile marketplace install and component inventory | Passed; six skills and one agent installed |
| Claude model-driven behavioral evals | Not run; require authenticated provider access and usage approval |
| Interactive session execution and visual inspection | Not run |
| Remote GitHub rules and CI execution | Not applied/run; local configuration only |

Claude's directory-listing check also reports a missing icon. That listing-only
warning does not change manifest validation; add an original supported icon
before directory submission. The verification above is a baseline, not a claim
that future edits or every catalog skill have been tested.
