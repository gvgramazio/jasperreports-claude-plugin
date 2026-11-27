"""Validate the plugin and marketplace with the pinned Claude Code CLI, install the plugin from a local Git snapshot into an isolated profile, and check the installed copy."""

import argparse
import filecmp
import json
import os
import re
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MARKETPLACE = "jasperreports-tools"
PLUGIN = "jasperreports"
PLUGIN_DIR = Path("plugins") / PLUGIN
REQUIRED_ASSETS = (".claude-plugin/plugin.json", "LICENSE", "README.md")
EXCLUDED_TOOLING = (".github", ".git", "docs", "tests", "scripts", "CLAUDE.md", "CONTRIBUTING.md", "commitlint.config.mjs", "requirements-dev.txt")
PASSED_ENV = ("PATH", "LANG", "LC_ALL", "SYSTEMROOT")


class CheckError(Exception):
    pass


def expected_inventory(plugin_dir):
    skills = sorted(path.name for path in (plugin_dir / "skills").iterdir() if path.is_dir())
    agents = sorted(path.stem for path in (plugin_dir / "agents").glob("*.md"))
    return {"skills": skills, "agents": agents}


def parse_details(text):
    """Read the component inventory printed by `claude plugin details`."""
    inventory = {}
    for kind in ("skills", "agents"):
        match = re.search(rf"^\s*{kind.capitalize()} \((\d+)\)(.*)$", text, re.MULTILINE)
        if not match:
            raise CheckError(f"no {kind} line in plugin details output")
        names = sorted(name.strip() for name in match.group(2).split(",") if name.strip())
        if len(names) != int(match.group(1)):
            raise CheckError(f"{kind} count {match.group(1)} does not match listed names {names}")
        inventory[kind] = names
    return inventory


def inventory_errors(expected, actual, source):
    errors = []
    for kind in ("skills", "agents"):
        missing = sorted(set(expected[kind]) - set(actual[kind]))
        unexpected = sorted(set(actual[kind]) - set(expected[kind]))
        if missing:
            errors.append(f"{source}: {kind} not discovered: {', '.join(missing)}")
        if unexpected:
            errors.append(f"{source}: unexpected {kind}: {', '.join(unexpected)}")
    return errors


def payload_errors(installed, repo_root):
    errors = [f"missing required asset {asset}" for asset in REQUIRED_ASSETS if not (installed / asset).is_file()]
    errors += [f"repository tooling shipped: {name}" for name in EXCLUDED_TOOLING if (installed / name).exists()]
    if (installed / "LICENSE").is_file() and not filecmp.cmp(installed / "LICENSE", repo_root / "LICENSE", shallow=False):
        errors.append("bundled LICENSE differs from the repository LICENSE")
    return errors


class Runner:
    def __init__(self, cli, work):
        self.cli = cli
        self.work = work
        self.replacements = [(str(work), "<tmp>"), (str(ROOT), "<repo>"), (str(Path.home()), "<home>")]

    def sanitize(self, text):
        for value, placeholder in self.replacements:
            text = text.replace(value, placeholder)
        return text

    def env(self, profile):
        env = {name: os.environ[name] for name in PASSED_ENV if name in os.environ}
        home = self.work / profile
        home.mkdir(parents=True, exist_ok=True)
        env.update(HOME=str(home), CLAUDE_CONFIG_DIR=str(home / ".claude"), TMPDIR=str(self.work), DISABLE_AUTOUPDATER="1", CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC="1")
        return env

    def run(self, profile, *args, cwd=None):
        return subprocess.run([self.cli, *args], cwd=cwd, env=self.env(profile), capture_output=True, text=True, timeout=300)

    def json_result(self, completed):
        lines = completed.stdout.strip().splitlines()
        try:
            return json.loads(lines[-1]) if lines else {}
        except json.JSONDecodeError:
            return {}

    def describe(self, completed):
        return self.sanitize((completed.stdout + completed.stderr).strip())


def snapshot(source, target):
    subprocess.run(["git", "init", "-q", str(target)], check=True)
    subprocess.run(["git", "-C", str(target), "fetch", "-q", "--depth", "1", str(source), "HEAD"], check=True)
    subprocess.run(["git", "-C", str(target), "checkout", "-q", "FETCH_HEAD"], check=True)


def validate(runner, target, label):
    completed = runner.run("validate", "plugin", "validate", "--strict", "--json", str(target))
    report = json.loads(completed.stdout)
    manifest = report.get("manifest") or {}
    if completed.returncode != 0 or not report.get("success"):
        raise CheckError(f"strict validation of {label} failed: {json.dumps(manifest.get('errors', []))} {json.dumps(manifest.get('warnings', []))}")
    findings = (report.get("directory") or {}).get("findings", [])
    blocking = [finding for finding in findings if finding.get("blocking")]
    if blocking:
        raise CheckError(f"blocking directory findings for {label}: {[finding['code'] for finding in blocking]}")
    for finding in findings:
        print(f"note: {label}: listing-only {finding.get('severity')} {finding.get('code')}: {finding.get('title')}")
    print(f"ok: strict validation of {label}")
    return report


def provided_inventory(report):
    provides = report.get("provides") or {}
    return {kind: sorted(name.split(":", 1)[-1] for name in provides.get(kind, [])) for kind in ("skills", "agents")}


def install(runner, snap, profile):
    added = runner.run(profile, "plugin", "marketplace", "add", str(snap), "--json")
    if added.returncode != 0 or runner.json_result(added).get("outcome") != "ok":
        raise CheckError(f"marketplace add failed: {runner.describe(added)}")
    return runner.run(profile, "plugin", "install", f"{PLUGIN}@{MARKETPLACE}", "--json")


def check_broken_source_fails(runner, snap):
    broken = runner.work / "broken"
    snapshot(snap, broken)
    manifest = broken / ".claude-plugin" / "marketplace.json"
    data = json.loads(manifest.read_text())
    for entry in data["plugins"]:
        entry["source"] = "./plugins/missing"
    manifest.write_text(json.dumps(data))
    completed = install(runner, broken, "broken-profile")
    if completed.returncode == 0 or runner.json_result(completed).get("outcome") != "failed":
        raise CheckError(f"install with a broken source path did not fail: {runner.describe(completed)}")
    print("ok: install with a broken source path fails")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--cli", default=str(Path(__file__).parent / "node_modules" / ".bin" / "claude"))
    args = parser.parse_args()
    with tempfile.TemporaryDirectory(prefix="plugin-install-") as tmp:
        runner = Runner(args.cli, Path(tmp).resolve())
        try:
            version = runner.run("validate", "--version")
            print(f"cli: {version.stdout.strip()}")
            snap = runner.work / "snapshot"
            snapshot(ROOT, snap)
            expected = expected_inventory(snap / PLUGIN_DIR)
            print(f"expected: {len(expected['skills'])} skills, {len(expected['agents'])} agents")
            report = validate(runner, snap / PLUGIN_DIR, "plugin")
            validate(runner, snap, "marketplace")
            errors = inventory_errors(expected, provided_inventory(report), "validator")
            completed = install(runner, snap, "profile")
            if completed.returncode != 0 or runner.json_result(completed).get("outcome") != "ok":
                raise CheckError(f"install failed: {runner.describe(completed)}")
            listed = json.loads(runner.run("profile", "plugin", "list", "--json").stdout)
            entry = next((item for item in listed if item.get("id") == f"{PLUGIN}@{MARKETPLACE}"), None)
            if not entry or not entry.get("enabled"):
                raise CheckError("installed plugin is not listed as enabled")
            installed = Path(entry["installPath"]).resolve()
            cache = (runner.work / "profile" / ".claude" / "plugins" / "cache").resolve()
            if cache not in installed.parents:
                raise CheckError(f"plugin was not installed into the profile cache: {runner.sanitize(str(installed))}")
            print(f"ok: installed {entry['id']} {entry.get('version')} into {runner.sanitize(str(installed))}")
            details = runner.run("profile", "plugin", "details", f"{PLUGIN}@{MARKETPLACE}")
            if details.returncode != 0:
                raise CheckError(f"plugin details failed: {runner.describe(details)}")
            errors += inventory_errors(expected, parse_details(details.stdout), "installed plugin")
            errors += inventory_errors(expected, expected_inventory(installed), "cached copy")
            errors += payload_errors(installed, ROOT)
            if errors:
                raise CheckError("; ".join(errors))
            print(f"ok: installed skills: {', '.join(expected['skills'])}")
            print(f"ok: installed agents: {', '.join(expected['agents'])}")
            check_broken_source_fails(runner, snap)
        except (CheckError, subprocess.SubprocessError, json.JSONDecodeError, OSError) as error:
            print(f"FAIL: {runner.sanitize(str(error))}", file=sys.stderr)
            return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
