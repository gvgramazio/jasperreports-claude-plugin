import json
from pathlib import Path
import re
import unittest
from unittest.mock import patch

import yaml


ROOT = Path(__file__).resolve().parents[1]
PLUGIN = ROOT / "plugins/jasperreports"


def markdown_document(path):
    text = path.read_text(encoding="utf-8")
    match = re.fullmatch(r"---\n(.*?)\n---\n(.*)", text, re.DOTALL)
    if match is None:
        raise ValueError(f"Missing frontmatter: {path}")
    metadata = yaml.safe_load(match.group(1))
    if not isinstance(metadata, dict):
        raise ValueError(f"Frontmatter must be a mapping: {path}")
    return metadata, match.group(2).strip()


class PluginTests(unittest.TestCase):
    def test_marketplace_resolves_to_the_plugin(self):
        manifest = json.loads((PLUGIN / ".claude-plugin/plugin.json").read_text())
        marketplace = json.loads((ROOT / ".claude-plugin/marketplace.json").read_text())
        self.assertRegex(manifest["name"], r"^[a-z0-9]+(?:-[a-z0-9]+)*$")
        self.assertRegex(manifest["version"], r"^\d+\.\d+\.\d+$")
        self.assertTrue(manifest["description"])
        self.assertTrue(manifest["author"]["name"])
        self.assertTrue(marketplace["owner"]["name"])
        sources = []
        for entry in marketplace["plugins"]:
            with self.subTest(plugin=entry["name"]):
                self.assertNotIn("..", entry["source"])
                source = (ROOT / entry["source"]).resolve()
                self.assertTrue(source.is_relative_to(ROOT / "plugins"))
                plugin = json.loads((source / ".claude-plugin/plugin.json").read_text())
                self.assertEqual(entry["name"], plugin["name"])
                sources.append(source)
        self.assertIn(PLUGIN, sources)
        self.assertFalse((ROOT / ".claude-plugin/plugin.json").exists())
        for component in ("skills", "agents", "evals"):
            self.assertTrue((PLUGIN / component).is_dir())
            self.assertFalse((ROOT / component).exists())
        self.assertFalse((PLUGIN / ".claude-plugin/skills").exists())
        for repository_only in ("tests", "docs", ".github", "CLAUDE.md", "CONTRIBUTING.md"):
            self.assertFalse((PLUGIN / repository_only).exists())

    def test_install_source_includes_complete_license(self):
        marketplace = json.loads((ROOT / ".claude-plugin/marketplace.json").read_text())
        for entry in marketplace["plugins"]:
            with self.subTest(plugin=entry["name"]):
                license_path = ROOT / entry["source"] / "LICENSE"
                self.assertTrue(license_path.is_file())
                self.assertFalse(license_path.is_symlink())
                self.assertEqual(license_path.read_bytes(), (ROOT / "LICENSE").read_bytes())

    def test_plugin_readme_meets_directory_minimum(self):
        text = (PLUGIN / "README.md").read_text(encoding="utf-8")
        prose = re.sub(r"```.*?```|`[^`]*`", " ", text, flags=re.DOTALL)
        self.assertGreaterEqual(len(re.findall(r"[A-Za-z0-9][\w'-]*", prose)), 40)

    def test_readmes_and_catalog_list_every_skill(self):
        skills = [path.parent.name for path in (PLUGIN / "skills").glob("*/SKILL.md")]
        for path in (ROOT / "README.md", PLUGIN / "README.md"):
            with self.subTest(path=path):
                commands = re.findall(r"\| `/jasperreports:([\w-]+)` \|",
                                      path.read_text(encoding="utf-8"))
                self.assertCountEqual(commands, skills)
        catalog = (ROOT / "docs/catalog.md").read_text(encoding="utf-8")
        implementations = re.findall(
            r"\[Implemented\]\(\.\./plugins/jasperreports/skills/([\w-]+)/SKILL\.md\)",
            catalog)
        self.assertCountEqual(implementations, skills)

    def test_components_have_valid_discovery_metadata(self):
        paths = list((PLUGIN / "skills").glob("*/SKILL.md"))
        self.assertTrue(paths)
        names = []
        for path in paths:
            with self.subTest(path=path):
                metadata, body = markdown_document(path)
                self.assertEqual(path.parent.name, metadata["name"])
                self.assertIsInstance(metadata["description"], str)
                self.assertLessEqual(len(metadata["description"]), 1024)
                self.assertTrue(body)
                names.append(metadata["name"])
        self.assertEqual(len(names), len(set(names)))
        agents = list((PLUGIN / "agents").glob("*.md"))
        self.assertIn(PLUGIN / "agents/report-reviewer.md", agents)
        for path in agents:
            with self.subTest(path=path):
                metadata, body = markdown_document(path)
                self.assertEqual(path.stem, metadata["name"])
                self.assertTrue(metadata["description"])
                self.assertTrue(body)
                tools = {value.strip() for value in metadata["tools"].split(",")}
                self.assertTrue(tools)
                self.assertTrue(tools <= {"Read", "Glob", "Grep"})

    def test_missing_reviewer_discovery_fails_validation(self):
        original_glob = Path.glob

        def without_reviewer(directory, pattern):
            return (path for path in original_glob(directory, pattern)
                    if path != PLUGIN / "agents/report-reviewer.md")

        with patch.object(Path, "glob", without_reviewer):
            result = unittest.TestResult()
            PluginTests("test_components_have_valid_discovery_metadata").run(result)
        self.assertFalse(result.errors)
        self.assertEqual(len(result.failures), 1)
        self.assertIn("report-reviewer.md", result.failures[0][1])

    def test_documentation_links_resolve_locally(self):
        paths = list(ROOT.glob("*.md"))
        for directory in ("docs", "plugins", ".github"):
            paths.extend((ROOT / directory).rglob("*.md"))
        for path in paths:
            if "results" in path.parts:
                continue
            text = path.read_text(encoding="utf-8")
            for destination in re.findall(r"\[[^\]]+\]\(([^)]+)\)", text):
                if re.match(r"^[a-z]+://", destination) or destination.startswith("#"):
                    continue
                target = destination.split("#", 1)[0]
                with self.subTest(path=path, destination=destination):
                    self.assertTrue((path.parent / target).exists())

    def test_every_skill_has_positive_edge_and_non_trigger_cases(self):
        coverage = {}
        negative = False
        for prompt in (PLUGIN / "evals").glob("*/prompt.md"):
            with self.subTest(case=prompt.parent.name):
                metadata, body = markdown_document(prompt)
                self.assertTrue(body)
                self.assertGreater(metadata["max_turns"], 0)
                self.assertGreater(metadata["timeout_seconds"], 0)
                self.assertTrue(set(metadata["allowed_tools"]) <= {"Read", "Glob", "Grep", "Skill"})
                tags = metadata["tags"]
                self.assertIsInstance(tags, list)
                self.assertEqual(len(set(tags) & {"positive", "edge", "non-trigger"}), 1)
                non_trigger = "non-trigger" in tags
                skill_tags = [tag for tag in tags if tag.startswith("skill:")]
                skill = None
                if skill_tags or not non_trigger:
                    self.assertEqual(len(skill_tags), 1)
                    skill = skill_tags[0].split(":", 1)[1]
                    self.assertTrue((PLUGIN / "skills" / skill / "SKILL.md").exists())
                graders = list((prompt.parent / "graders").glob("*.md"))
                self.assertTrue(graders)
                selection = False
                outcome = False
                for path in graders:
                    grader, rubric = markdown_document(path)
                    if grader["type"] == "llm":
                        self.assertTrue(rubric)
                        outcome = True
                    elif grader["type"] == "tool_used":
                        self.assertEqual(grader["tool"], "Skill")
                        re.compile(grader["input_match"])
                        selection = True
                        if non_trigger:
                            self.assertEqual(grader["min"], 0)
                            self.assertEqual(grader["max"], 0)
                            self.assertEqual(grader["arm"], "both")
                        else:
                            self.assertGreater(grader.get("min", 1), 0)
                            self.assertNotEqual(grader.get("max"), 0)
                    else:
                        self.fail(f"Unexpected grader type: {grader['type']}")
                self.assertTrue(outcome)
                self.assertTrue(selection)
                if skill is not None:
                    patterns = [
                        markdown_document(path)[0].get("input_match", "")
                        for path in graders
                    ]
                    self.assertTrue(any(re.search(pattern, f'{{"skill":"jasperreports:{skill}"}}')
                                        for pattern in patterns if pattern))
                    coverage.setdefault(skill, set()).update(tags)
                else:
                    negative = True
        for path in (PLUGIN / "skills").glob("*/SKILL.md"):
            with self.subTest(skill=path.parent.name):
                self.assertIn("positive", coverage.get(path.parent.name, set()))
                self.assertIn("edge", coverage.get(path.parent.name, set()))
                self.assertIn("non-trigger", coverage.get(path.parent.name, set()))
        self.assertTrue(negative)

    def test_non_trigger_graders_match_only_the_intended_skills(self):
        skills = {path.parent.name for path in (PLUGIN / "skills").glob("*/SKILL.md")}
        for prompt in (PLUGIN / "evals").glob("*/prompt.md"):
            metadata, _ = markdown_document(prompt)
            if "non-trigger" not in metadata["tags"]:
                continue
            excluded = {tag.split(":", 1)[1] for tag in metadata["tags"]
                        if tag.startswith("skill:")}
            forbidden = excluded or skills | {"future-skill"}
            allowed = (skills | {f"other-plugin:{skill}" for skill in skills} |
                       {f"jasperreports-extra:{skill}" for skill in skills} |
                       {f"jasperreports:{skill}" for skill in skills - forbidden})
            for path in (prompt.parent / "graders").glob("*.md"):
                grader, _ = markdown_document(path)
                if grader["type"] != "tool_used":
                    continue
                pattern = grader["input_match"]
                for separators in ((",", ":"), (", ", ": ")):
                    for skill in forbidden:
                        with self.subTest(case=prompt.parent.name, rejected=skill,
                                          separators=separators):
                            call = json.dumps({"skill": f"jasperreports:{skill}"},
                                              separators=separators)
                            self.assertRegex(call, pattern)
                    for skill in allowed:
                        with self.subTest(case=prompt.parent.name, allowed=skill,
                                          separators=separators):
                            call = json.dumps({"skill": skill, "args": "jasperreports:author"},
                                              separators=separators)
                            self.assertNotRegex(call, pattern)

    def test_ruleset_required_checks_are_real_unfiltered_jobs(self):
        ruleset = json.loads((ROOT / ".github/branch-ruleset.json").read_text())
        required = next(rule["parameters"]["required_status_checks"]
                        for rule in ruleset["rules"]
                        if rule["type"] == "required_status_checks")
        jobs = set()
        for path in (ROOT / ".github/workflows").glob("*.yml"):
            if path.name == "release.yml":
                continue
            # BaseLoader preserves "on" as a string rather than YAML 1.1's boolean.
            workflow = yaml.load(path.read_text(), Loader=yaml.BaseLoader)
            permissions = workflow["permissions"]
            self.assertEqual(permissions["contents"], "read")
            self.assertTrue(set(permissions) <= {"contents", "pull-requests"})
            self.assertTrue(all(value == "read" for value in permissions.values()))
            self.assertIn("pull_request", workflow["on"])
            self.assertNotIn("pull_request_target", workflow["on"])
            event = workflow["on"]["pull_request"]
            if isinstance(event, dict):
                self.assertNotIn("paths", event)
                self.assertNotIn("paths-ignore", event)
            jobs.update(job.get("name", name) for name, job in workflow["jobs"].items())
        self.assertTrue({check["context"] for check in required} <= jobs)
        self.assertTrue({"pr-title", "commitlint"} <=
                        {check["context"] for check in required})

    def test_release_workflow_scopes_write_access_to_a_pinned_action(self):
        workflow = yaml.load((ROOT / ".github/workflows/release.yml").read_text(),
                             Loader=yaml.BaseLoader)
        self.assertEqual(workflow["on"], {"push": {"branches": ["master"]}})
        self.assertEqual(workflow["permissions"], {"contents": "read"})
        self.assertEqual(set(workflow["jobs"]), {"release-please"})
        job = workflow["jobs"]["release-please"]
        self.assertEqual(job["permissions"], {"contents": "write", "issues": "write",
                                              "pull-requests": "write"})
        self.assertEqual(len(job["steps"]), 2)
        release, stable = job["steps"]
        self.assertRegex(release["uses"],
                         r"^googleapis/release-please-action@[0-9a-f]{40}$")
        self.assertEqual(stable["if"],
                         "${{ steps.release.outputs.release_created == 'true' }}")
        self.assertEqual(stable["env"]["RELEASE_SHA"],
                         "${{ steps.release.outputs.sha }}")
        self.assertIn("git/refs/heads/stable", stable["run"])
        self.assertIn("force=false", stable["run"])

    def test_stable_ruleset_blocks_deletion_and_force_pushes(self):
        ruleset = json.loads((ROOT / ".github/stable-ruleset.json").read_text())
        self.assertEqual(ruleset["conditions"]["ref_name"]["include"],
                         ["refs/heads/stable"])
        self.assertEqual({rule["type"] for rule in ruleset["rules"]},
                         {"deletion", "non_fast_forward"})

    def test_release_manifest_matches_plugin_version(self):
        config = json.loads((ROOT / "release-please-config.json").read_text())
        manifest = json.loads((ROOT / ".release-please-manifest.json").read_text())
        plugin = json.loads((PLUGIN / ".claude-plugin/plugin.json").read_text())
        marketplace = json.loads((ROOT / ".claude-plugin/marketplace.json").read_text())
        self.assertEqual(set(manifest), set(config["packages"]))
        self.assertEqual(manifest["."], plugin["version"])
        self.assertEqual(config["packages"]["."]["component"], plugin["name"])
        self.assertIn({"type": "json", "path": "plugins/jasperreports/.claude-plugin/plugin.json",
                       "jsonpath": "$.version"}, config["packages"]["."]["extra-files"])
        self.assertNotIn("version", marketplace["plugins"][0])

    def test_commit_checks_run_for_new_and_updated_pull_requests(self):
        workflow = yaml.load((ROOT / ".github/workflows/pr-title.yml").read_text(),
                             Loader=yaml.BaseLoader)
        self.assertTrue({"opened", "edited", "synchronize", "reopened"} <=
                        set(workflow["on"]["pull_request"]["types"]))
        self.assertEqual(workflow["permissions"]["pull-requests"], "read")
        title_steps = workflow["jobs"]["pr-title"]["steps"]
        self.assertTrue(any(step.get("uses", "").startswith(
            "amannn/action-semantic-pull-request@") for step in title_steps))
        commit_steps = workflow["jobs"]["commitlint"]["steps"]
        self.assertTrue(any(
            step.get("uses", "").startswith("actions/checkout@") and
            step.get("with", {}).get("fetch-depth") == "0" and
            step.get("with", {}).get("ref") == "${{ github.event.pull_request.head.sha }}"
            for step in commit_steps))
        self.assertTrue(any(
            '--from "$BASE_SHA" --to "$HEAD_SHA"' in step.get("run", "") and
            step.get("env", {}).get("BASE_SHA") == "${{ github.event.pull_request.base.sha }}" and
            step.get("env", {}).get("HEAD_SHA") == "${{ github.event.pull_request.head.sha }}"
            for step in commit_steps))
