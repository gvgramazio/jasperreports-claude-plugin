# Plugin architecture and platform boundaries

## Layout

```text
.claude-plugin/            Marketplace manifest listing the plugin below
plugins/jasperreports/     The plugin; the only folder copied on install
  .claude-plugin/          Plugin manifest
  skills/                  One SKILL.md per implemented skill (24)
  agents/                  Read-only report reviewer
  evals/                   Claude behavioral prompts and graders
tests/                     Packaging/governance tests and Java runtime fixture
docs/                      Catalog, platform, testing, governance
.github/                   CI, issue/PR templates, CODEOWNERS, ruleset template
```

Keep repository tooling out of `plugins/jasperreports/`; its committed payload ships to users and is what Anthropic's directory validates and scans. Evals stay inside it because `claude plugin eval` only reads eval directories within the plugin. Generated eval results are ignored local evidence, not part of the committed distribution.

Use standard component discovery; the manifest need not repeat skill/agent paths.
Keep task guidance inside skills. A plugin-root CLAUDE.md is not injected as
instructions into a consuming repository merely because the plugin is installed.
The skills are self-contained so they do not depend on that mechanism or on
uninstalled sibling skills. Users do not need Python or Java just to load them.

## What a plugin can provide

According to [Claude's component reference](https://code.claude.com/docs/en/plugins/components.md)
and [platform matrix](https://claude.com/docs/plugins/platform-support):

| Component | Code | Chat | Cowork | Recommendation |
| --- | --- | --- | --- | --- |
| Skills / slash commands | Yes | Yes | Yes | Start here; prefer skills over legacy commands |
| Agents | Yes | Ignored | Yes | Bounded report reviewer initially |
| Hooks | Yes | Ignored | Yes | Add only with opt-in, scoped execution |
| Remote MCP | Yes | Connector setup needed | Connector setup needed | Later, for a real remote service |
| Local MCP | Yes | Ignored | Local sessions | Later, for local compile/render/inspect tools |
| LSP, output styles, themes | Yes | Ignored | Ignored | Not needed initially |
| Top-level bin executables | Yes | Plugin rejected | Plugin rejected | Avoid for portable distribution |

Additional Code components include workflows, monitors and JavaScript hook
modules ("mods"). Some formats are experimental/version-dependent. They add
complexity and are not needed to demonstrate JasperReports value.

## Why Code first

Code can work in a repository with its actual Java classpath and build commands.
Chat can reason over supplied files, but cannot be assumed to compile with the
user's local Maven/JDK installation. Cowork can delegate file tasks; Java/build
access still needs to be checked. Code terminal, IDE extension, and desktop Code
tab share the Code plugin concept; it is not itself an IDE extension.

Keep instructions portable: identify tools before running them, request missing
context, and report unverified work explicitly. Do not substitute a generic XML
parser for the JasperReports compiler or claim a rendered result without one.
Test each surface before advertising support. Chat/Cowork installation uses
account-level Customize > Plugins; Code uses its plugin commands and local scopes.
See the platform matrix for current installation/sync behavior.

## Agents versus skills

A skill supplies reusable task instructions. An agent is a separate worker with
its own context and tool boundary. The initial reviewer has only Read/Glob/Grep;
it reports evidence and cannot change files, execute templates, or run tests.
Do not delegate every edit to several agents: pass a bounded objective and the
report/version/output context only when independent review is useful.

## Future local MCP

First reuse the consuming project's Maven/Gradle test pipeline. If repeated
use justifies MCP, expose narrow tools for compile, fill-with-fixture, export,
and output inspection. Return structured stage/error/artifact information.
Require explicit allowed workspace paths, bounded CPU/memory/time/output,
trusted templates, fresh per-fill data sources, and a separate process.
JasperReports evaluates code; an MCP wrapper is not inherently a sandbox.
Do not expose arbitrary shell commands or production SQL credentials.

A remote service for chat adds hosting, access control, secret management,
retention and upload policies. It should be a separate, explicitly approved
project, not a hidden dependency of these instruction-only skills.
