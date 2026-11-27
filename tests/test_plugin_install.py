import importlib.util
from pathlib import Path
import tempfile
import unittest


ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("check_install", ROOT / "tests/plugin-install/check_install.py")
check_install = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(check_install)

DETAILS = """jasperreports 0.1.0
Component inventory
  Skills (2)  author, debug
  Agents (1)  report-reviewer
  Hooks (0)
"""


class PluginInstallCheckTests(unittest.TestCase):
    def test_details_inventory_is_parsed_and_counts_are_checked(self):
        self.assertEqual(check_install.parse_details(DETAILS), {"skills": ["author", "debug"], "agents": ["report-reviewer"]})
        with self.assertRaises(check_install.CheckError):
            check_install.parse_details(DETAILS.replace("Skills (2)", "Skills (3)"))
        with self.assertRaises(check_install.CheckError):
            check_install.parse_details(DETAILS.replace("  Agents (1)  report-reviewer\n", ""))

    def test_undiscovered_and_unexpected_components_are_reported(self):
        expected = {"skills": ["author", "debug"], "agents": ["report-reviewer"]}
        actual = {"skills": ["author", "stale"], "agents": []}
        errors = check_install.inventory_errors(expected, actual, "installed plugin")
        self.assertIn("installed plugin: skills not discovered: debug", errors)
        self.assertIn("installed plugin: unexpected skills: stale", errors)
        self.assertIn("installed plugin: agents not discovered: report-reviewer", errors)

    def test_payload_requires_identical_license_and_excludes_repository_tooling(self):
        with tempfile.TemporaryDirectory() as tmp:
            installed = Path(tmp)
            (installed / ".claude-plugin").mkdir()
            (installed / ".claude-plugin/plugin.json").write_text("{}")
            (installed / "README.md").write_text("readme")
            self.assertIn("missing required asset LICENSE", check_install.payload_errors(installed, ROOT))
            (installed / "LICENSE").write_text("changed")
            (installed / "tests").mkdir()
            errors = check_install.payload_errors(installed, ROOT)
            self.assertIn("bundled LICENSE differs from the repository LICENSE", errors)
            self.assertIn("repository tooling shipped: tests", errors)
            (installed / "LICENSE").write_bytes((ROOT / "LICENSE").read_bytes())
            (installed / "tests").rmdir()
            self.assertEqual(check_install.payload_errors(installed, ROOT), [])


if __name__ == "__main__":
    unittest.main()
