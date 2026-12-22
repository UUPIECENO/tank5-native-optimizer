"""Regression tests for the AI context inventory and policy checker."""
from __future__ import annotations
import tempfile
import unittest
from pathlib import Path
from peanuts.scripts.agent_context_audit import check_registry, classify, discover_agent_files

def fixture(root: Path) -> dict:
    (root / "AGENTS.md").write_text("# Rules\n", encoding="utf-8")
    (root / "CLAUDE.md").write_text("AGENTS.md\n", encoding="utf-8")
    (root / "peanuts-docs/agents").mkdir(parents=True)
    (root / "peanuts-docs/agents/README.md").write_text("[Guide](01.md)\n", encoding="utf-8")
    (root / "peanuts-docs/agents/01.md").write_text("# Task\n", encoding="utf-8")
    (root / "implementation.py").write_text("# gate\n", encoding="utf-8")
    (root / "test_gate.py").write_text("# regression\n", encoding="utf-8")
    (root / "docs").mkdir(exist_ok=True)
    (root / "docs/SCOPE.md").write_text("Android only project.\n", encoding="utf-8")
    return {
        "schema_version": 1,
        "entrypoint": {
            "canonical_instructions": "AGENTS.md",
            "claude_alias": {"path": "CLAUDE.md", "target": "AGENTS.md"},
            "task_router": "peanuts-docs/agents/README.md",
        },
        "limits": {"bootstrap_max_bytes": 1024, "task_router_max_bytes": 1024},
        "agent_instruction_files": ["AGENTS.md", "CLAUDE.md"],
        "load_rules": [
            {"pattern": "AGENTS.md", "tier": "always", "reason": "Root rulebook"},
            {"pattern": "CLAUDE.md", "tier": "alias", "reason": "Pointer"},
            {"pattern": "peanuts-docs/agents/README.md", "tier": "router", "reason": "Route"},
            {"pattern": "peanuts-docs/agents/*.md", "tier": "task", "reason": "Task docs"},
            {"pattern": "*.md", "tier": "on-demand", "reason": "Fallback"},
        ],
        "automated_rules": [{
            "id": "gate", "source": "AGENTS.md#Rules",
            "implementation": "implementation.py:check", "regression_test": "test_gate.py:test"
        }],
        "human_judgement_rules": [{
            "id": "acceptance", "source": "AGENTS.md#Rules", "why_human": "Needs human judgement."
        }],
        "scope_boundaries": [{
            "path": "docs/SCOPE.md", "forbidden_terms": ["NEON EDEN", "Windows PC"]
        }],
    }

class AgentContextAuditTests(unittest.TestCase):
    def test_discovery_finds_cursor_and_skill_files(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / ".cursor/rules").mkdir(parents=True)
            (root / ".cursor/rules/security.mdc").write_text("rule", encoding="utf-8")
            (root / ".windsurf/rules").mkdir(parents=True)
            (root / ".windsurf/rules/review.md").write_text("rule", encoding="utf-8")
            (root / ".clinerules").write_text("rule", encoding="utf-8")
            (root / "skills/example").mkdir(parents=True)
            (root / "skills/example/SKILL.md").write_text("skill", encoding="utf-8")
            self.assertEqual(discover_agent_files(root), [".clinerules", ".cursor/rules/security.mdc", ".windsurf/rules/review.md", "skills/example/SKILL.md"])

    def test_load_rules_use_first_matching_specific_rule(self):
        rules = [{"pattern": "AGENTS.md", "tier": "always"}, {"pattern": "*.md", "tier": "on-demand"}]
        self.assertEqual(classify("AGENTS.md", rules), "always")
        self.assertEqual(classify("docs/README.md", rules), "on-demand")

    def test_valid_contract_passes(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            self.assertEqual(check_registry(root, fixture(root)), [])

    def test_unregistered_agent_instruction_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            registry = fixture(root)
            (root / ".cursorrules").write_text("hidden rules", encoding="utf-8")
            self.assertTrue(any("agent_instruction_files" in e for e in check_registry(root, registry)))

    def test_wrong_claude_alias_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            registry = fixture(root)
            (root / "CLAUDE.md").write_text("second rulebook", encoding="utf-8")
            self.assertTrue(any("one-line AGENTS.md pointer" in e for e in check_registry(root, registry)))

    def test_oversized_bootstrap_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            registry = fixture(root)
            (root / "AGENTS.md").write_text("x" * 2048, encoding="utf-8")
            self.assertTrue(any("startup budget" in e for e in check_registry(root, registry)))

    def test_broken_task_router_link_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            registry = fixture(root)
            (root / "peanuts-docs/agents/README.md").write_text("[Missing](missing-guide.md)\n", encoding="utf-8")
            self.assertTrue(any("broken local link" in e for e in check_registry(root, registry)))

    def test_missing_implementation_or_test_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            registry = fixture(root)
            registry["automated_rules"][0]["regression_test"] = "missing_test.py"
            self.assertTrue(any("regression_test does not exist" in e for e in check_registry(root, registry)))

    def test_cross_project_scope_contamination_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            registry = fixture(root)
            (root / "docs/SCOPE.md").write_text("NEON EDEN belongs to another project.\n", encoding="utf-8")
            self.assertTrue(any("cross-project scope marker" in e for e in check_registry(root, registry)))

if __name__ == "__main__":
    unittest.main()
