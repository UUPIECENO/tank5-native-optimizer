# AI context policy

## Purpose

This repository contains multiple code and documentation areas. Loading every Markdown file into every AI session wastes context and increases the chance of following stale or unrelated instructions. This policy defines a small boot sequence and task-scoped retrieval. The machine-readable source of truth is docs/AI_CONTEXT_REGISTRY.json; the audit is peanuts/scripts/agent_context_audit.py.

## Minimum context sequence

1. **Always:** read AGENTS.md. CLAUDE.md is only an alias to that file, not a second rulebook.
2. **Route by task:** read peanuts-docs/agents/README.md for Peanuts Native Android work, then load only the one task guide needed (01 through 08). Do not preload all agent guides.
3. **Retrieve evidence on demand:** open the relevant source, test, profile, generated index, reference page or work-log entry. Prefer exact files and line ranges.
4. **Before a PR:** run python3 peanuts/scripts/pr_ready.py and the checks listed by CI. Read only the relevant section of CONTRIBUTING.md when a human review decision is needed.

## Never preload these files in full

- PEANUTS.md: code map and chronology. Read its map and only relevant/latest entries.
- CONTRIBUTING.md: detailed contributor manual. Read by section and run mechanical checks.
- docs/CHATGPT_HANDOVER.md and docs/NEXT_CHAT_PROMPT.md: rolling handovers. The newest top-level section is current; older sections are historical.
- docs/agents/: inherited nxnative / Apple / Metal material. It is not the default Android/Vulkan guide.
- peanuts-docs/agents/game-patches.md and symptoms.md: generated lookup indexes. Search exact title, build, patch or symptom; never load wholesale.
- docs/reference/ and peanuts-docs/reference/: technical references. Retrieve only the relevant page or section.
- docs/WORKLOG/ and docs/NEON_EDEN_PROGRESS.md: historical records, not startup prompts.

## What should become code

Use code, schemas and CI for deterministic requirements: path and file rules, profile formats, generated documentation freshness, forbidden artifacts, commit metadata, documentation style, structural architecture checks and test expectations. Existing enforcement includes check-publish.sh, pr_ready.py, check-profiles.sh, docs_patches.py --check, docs_symptoms.py --check and docs_style.py.

Keep prose only where code cannot safely decide: product intent, rationale, trade-offs, threat models, device/driver observations, visual quality and human acceptance. Such text must identify its source and link to evidence. Do not delete a safety or legal rule merely because it is difficult to lint.

## Context budget and evidence

python3 peanuts/scripts/agent_context_audit.py --check validates this policy. --json inventories every Markdown file, its load tier, exact duplicate groups and the newest section size in rolling handovers. The byte count is exact; bytes divided by four is only a rough token estimate, not a model tokenizer measurement.

A document earns startup context only when it contains a rule that affects almost every task and cannot yet be enforced elsewhere. Otherwise it is task-scoped, searchable or historical. Any move from startup to on-demand must keep a working route to the information and pass audit tests.
