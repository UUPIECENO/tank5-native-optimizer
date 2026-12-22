#!/usr/bin/env python3
"""Inventory Markdown and enforce the AI context-loading contract."""
from __future__ import annotations
import argparse
import fnmatch
import hashlib
import json
import os
import re
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
REGISTRY = Path("docs/AI_CONTEXT_REGISTRY.json")
AGENT_NAMES = {
    "agents.md", "claude.md", "gemini.md", "skill.md", ".cursorrules",
    ".clinerules", ".windsurfrules", "copilot-instructions.md",
    "junie-guidelines.md",
}


def rel(path, root):
    return path.relative_to(root).as_posix()


def discover_agent_files(root):
    found = []
    for path in root.rglob("*"):
        if not path.is_file():
            continue
        name, item = path.name.lower(), rel(path, root)
        agent_dirs = (
            ".cursor/rules/", ".github/instructions/", ".github/agents/",
            ".github/prompts/", ".clinerules/", ".windsurf/rules/",
            ".roo/rules/", ".continue/rules/", ".amazonq/rules/",
            ".kiro/steering/", ".junie/", ".vscode/",
        )
        if (name in AGENT_NAMES or item.startswith(agent_dirs)
                or item.endswith(".instructions.md") or item.endswith(".prompt.md")
                or ("/skills/" in f"/{item.lower()}/" and name == "skill.md")):
            found.append(item)
    return sorted(set(found))


def classify(path, rules):
    for rule in rules:
        pattern = rule.get("pattern")
        if isinstance(pattern, str) and fnmatch.fnmatchcase(path, pattern):
            return str(rule.get("tier", "unclassified"))
    return "unclassified"


def latest_h1_bytes(path):
    try:
        lines = path.read_bytes().splitlines(keepends=True)
    except OSError:
        return 0
    started, kept = False, []
    for line in lines:
        if re.match(rb"^#\s", line):
            if started:
                break
            started = True
        if started:
            kept.append(line)
    return sum(map(len, kept))


def local_links(content):
    for match in re.finditer(r"(?<!!)\[[^\]]*\]\(([^)]+)\)", content):
        raw = match.group(1).strip().split()[0].strip("<>")
        if (not raw or raw.startswith("#") or raw.startswith("//")
                or re.match(r"^[A-Za-z][A-Za-z0-9+.-]*:", raw)):
            continue
        target = raw.split("#", 1)[0].split("?", 1)[0]
        if target:
            yield target


def check_links(root, source):
    path, errors = root / source, []
    if not path.is_file():
        return [f"{source}: source file is missing"]
    for target in local_links(path.read_text(encoding="utf-8")):
        resolved = (path.parent / target).resolve()
        try:
            resolved.relative_to(root.resolve())
        except ValueError:
            errors.append(f"{source}: link escapes repository: {target}")
            continue
        if not resolved.exists():
            errors.append(f"{source}: broken local link: {target}")
    return errors


def check_registry(root, registry):
    errors = []
    entry = registry.get("entrypoint", {})
    if not isinstance(entry, dict):
        return ["entrypoint must be an object"]
    canonical, alias, router = (entry.get("canonical_instructions"),
                                entry.get("claude_alias"), entry.get("task_router"))
    if canonical != "AGENTS.md" or not isinstance(canonical, str) or not (root / canonical).is_file():
        errors.append("canonical instructions must exist at AGENTS.md")
    if not isinstance(alias, dict) or alias.get("path") != "CLAUDE.md" or alias.get("target") != canonical:
        errors.append("claude_alias must map CLAUDE.md to AGENTS.md")
    else:
        p = root / alias["path"]
        if not p.exists():
            errors.append("CLAUDE.md alias is missing")
        elif p.is_symlink() and os.readlink(p) != alias["target"]:
            errors.append("CLAUDE.md symlink must point directly to AGENTS.md")
        elif not p.is_symlink() and p.read_text(encoding="utf-8").strip() != alias["target"]:
            errors.append("CLAUDE.md must be a symlink or one-line AGENTS.md pointer")
    if not isinstance(router, str) or not (root / router).is_file():
        errors.append(f"task router is missing: {router}")

    limits = registry.get("limits", {})
    if not isinstance(limits, dict):
        errors.append("limits must be an object")
        limits = {}
    for name, limit_key, description in (
        (canonical, "bootstrap_max_bytes", "startup"),
        (router, "task_router_max_bytes", "task-router"),
    ):
        if isinstance(name, str) and (root / name).is_file():
            limit = limits.get(limit_key, 0)
            if isinstance(limit, int) and (root / name).stat().st_size > limit:
                errors.append(f"{name} exceeds the {description} budget of {limit} bytes")

    declared = sorted(registry.get("agent_instruction_files", []))
    actual = discover_agent_files(root)
    if declared != actual:
        errors.append(f"agent_instruction_files differs from discovered files: declared={declared!r}, actual={actual!r}")

    patterns = set()
    for rule in registry.get("load_rules", []):
        if not isinstance(rule, dict) or not isinstance(rule.get("pattern"), str) or not rule.get("tier") or not rule.get("reason"):
            errors.append("each load rule needs pattern, tier and reason")
            continue
        if rule["pattern"] in patterns:
            errors.append(f"duplicate load rule pattern: {rule['pattern']}")
        patterns.add(rule["pattern"])
    if not patterns:
        errors.append("load_rules must be a non-empty list")

    ids = set()
    for rule in registry.get("automated_rules", []):
        rule_id = rule.get("id") if isinstance(rule, dict) else None
        if not isinstance(rule_id, str) or not rule_id or rule_id in ids:
            errors.append(f"invalid or duplicate automated rule id: {rule_id}")
            continue
        ids.add(rule_id)
        for field in ("source", "implementation", "regression_test"):
            value = rule.get(field)
            if not isinstance(value, str) or not value:
                errors.append(f"{rule_id}: missing {field}")
            elif field != "source" and not (root / value.split(":", 1)[0]).is_file():
                errors.append(f"{rule_id}: referenced {field} does not exist: {value}")
    for item in registry.get("human_judgement_rules", []):
        if not isinstance(item, dict) or not item.get("id") or not item.get("source") or not item.get("why_human"):
            errors.append("each human_judgement_rules entry needs id, source and why_human")
    for boundary in registry.get("scope_boundaries", []):
        if not isinstance(boundary, dict) or not isinstance(boundary.get("path"), str):
            errors.append("each scope boundary needs a path")
            continue
        target = root / boundary["path"]
        if not target.is_file():
            errors.append(f"scope boundary file is missing: {boundary['path']}")
            continue
        content = target.read_text(encoding="utf-8").casefold()
        for forbidden in boundary.get("forbidden_terms", []):
            if not isinstance(forbidden, str) or not forbidden:
                errors.append(f"{boundary['path']}: invalid forbidden term")
            elif forbidden.casefold() in content:
                errors.append(f"{boundary['path']}: cross-project scope marker found: {forbidden}")

    for source in registry.get("link_check_files", []):
        if not isinstance(source, str):
            errors.append(f"invalid link_check_files entry: {source!r}")
        else:
            errors.extend(check_links(root, source))
    if isinstance(router, str) and router not in registry.get("link_check_files", []):
        errors.extend(check_links(root, router))
    return errors


def inventory(root, registry):
    files = sorted((p for p in root.rglob("*") if p.is_file() and p.suffix.lower() in {".md", ".mdx"}), key=lambda p: rel(p, root))
    counts, hashes, rows = defaultdict(lambda: {"files": 0, "bytes": 0}), defaultdict(list), []
    for path in files:
        name, data = rel(path, root), path.read_bytes()
        tier = classify(name, registry.get("load_rules", []))
        counts[tier]["files"] += 1
        counts[tier]["bytes"] += len(data)
        hashes[hashlib.sha256(data).hexdigest()].append(name)
        rows.append({"path": name, "bytes": len(data), "tier": tier})
    duplicates = [{"sha256": sha, "paths": names} for sha, names in sorted(hashes.items()) if len(names) > 1]
    rolling = []
    for name in registry.get("rolling_history_files", []):
        path = root / name
        if path.is_file():
            total, newest = path.stat().st_size, latest_h1_bytes(path)
            rolling.append({"path": name, "total_bytes": total, "latest_h1_section_bytes": newest, "not_loaded_bytes": max(0, total-newest)})
    total = sum(row["bytes"] for row in rows)
    return {
        "schema_version": 1,
        "markdown_file_count": len(rows),
        "markdown_total_bytes": total,
        "markdown_total_mib": round(total / (1024 * 1024), 3),
        "estimated_tokens_at_four_bytes_each": total // 4,
        "agent_instruction_files": discover_agent_files(root),
        "load_tiers": dict(sorted(counts.items())),
        "exact_duplicate_groups": duplicates,
        "largest_markdown_files": sorted(rows, key=lambda x: (-x["bytes"], x["path"]))[:20],
        "rolling_history_latest_sections": rolling,
        "paths": rows,
    }


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--json", action="store_true")
    args = parser.parse_args(argv)
    try:
        registry = json.loads((ROOT / REGISTRY).read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"agent-context-audit: cannot read registry: {exc}", file=sys.stderr)
        return 2
    errors = check_registry(ROOT, registry)
    if args.json:
        print(json.dumps(inventory(ROOT, registry), ensure_ascii=False, indent=2))
        return 1 if errors else 0
    if errors:
        print("agent-context-audit: FAIL")
        for error in errors:
            print(f"  - {error}")
        return 1
    if args.check:
        result = inventory(ROOT, registry)
        print(f"agent-context-audit: clean ({result['markdown_file_count']} Markdown files, {result['markdown_total_bytes']} bytes, {len(result['exact_duplicate_groups'])} exact duplicate groups)")
        for tier, count in result["load_tiers"].items():
            print(f"  {tier}: {count['files']} files / {count['bytes']} bytes")
        return 0
    print("Use --check or --json.")
    return 2


if __name__ == "__main__":
    raise SystemExit(main())
