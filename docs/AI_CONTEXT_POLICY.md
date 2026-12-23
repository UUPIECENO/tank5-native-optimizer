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

## Architecture invariants and their evidence

The architecture document is a decision record, not a requirement to preload the whole architecture chapter. Deterministic rules should have executable checks. Claims that depend on counterfactual gameplay or physical-device evidence remain human acceptance.

| Architecture rule | Executable evidence | What it does not prove |
|---|---|---|
| P2: shared-engine and one-title profile changes stay separate | `pr_ready.py` and `test_pr_ready.py` | Whether the chosen fix is the correct root cause |
| P2: profile patch code uses the frozen API | `test_patch_api.py` | Whether an individual patch produces correct gameplay |
| P4: observation-gate numbers agree across profile, C and rewriter tables | `test_obs_gates.py` | Whether a new gate is the right semantic boundary |
| P4: old packs remain readable as optional rows are added | `PackContract` and `test_android_pack_contract.py` | Whether every future consumer handles every new row correctly |
| P4: retained rewriter copies remain output-equivalent | `test_rewriter_equiv.py` | Device performance or game stability after a real title update |
| P5: shared code does not hard-code game title IDs or profile build IDs | `check_game_ids.py` and `test_game_ids.py` | Per-title behavior that does not contain literal IDs |

The machine-readable registry maps these rules to their source, implementation and regression test. P3's core-gap repair target of zero is counted by `game_levels.py`, but is not currently a hard CI gate. Retiring each repair row requires a verified shared fix that replaces the workaround without game regressions.

Real-device boot, driver coverage, multi-game A/B runs, visual quality, gameplay acceptance, root-cause-versus-workaround decisions and product trade-offs remain human sign-off items. Do not turn a successful compile or static test into a claim of physical-device proof.

## NEON EDEN deterministic invariants

NEON EDEN local dispatch is an account-level, local-only 24-hour cycle. Its deterministic transaction contract is enforced by `LocalDispatchLedger.java` and `HybridEconomyRulesJvmTest.java`: reward caps and revision overflow must fail before any cycle, balance, clock or revision field changes; restored active cycles must not begin after their last observed clock timestamp. The JVM contract workflow compiles these rules independently of Android UI code. This does not prove that offline wall-clock time is trustworthy, that a rooted device cannot replay an older authenticated save, or that local balances can become global assets; those remain explicit security boundaries.

## NEON EDEN Godot gameplay contracts

The Godot prototype's deterministic case, fishing, crafting, shop and save-migration rules are implemented in `games/neon_eden_steam/scripts/game_rules.gd`. The property suite `games/neon_eden_steam/tests/rules_property_test.gd` checks all 100 fishing rolls, all six evidence orderings, both documented endings, action failure purity, material/currency deltas and schema migration. These tests prove only the tested local rule model; they do not establish that the broader G1 world, NPC schedules, combat AI, multiplayer systems, or human-facing visual/gameplay quality are complete.

## NEON EDEN save-state contract

Godot save loading must migrate only supported older schemas, validate the complete state shape and bounded values, and reject malformed or newer unsupported schemas without replacing the current in-memory state. The executable contract is `NeonEdenGameRules.validate_state`, called by `GameState.load_game`, with boundary and migration cases in `rules_property_test.gd`. A valid local ConfigFile save is still local prototype data; this validation is not encryption, server authority, anti-replay protection or proof of trusted device time.

## NEON EDEN clock performance invariant

`GameState._advance_time` must calculate elapsed days and the minute remainder in constant time. Daily energy regeneration saturates at 100, so no more than two +55 day increments can affect the result. `rules_property_test.gd` compares normal intervals against the original day-by-day semantics and checks a one-trillion-minute jump. This proves the implemented arithmetic and output equivalence for the tested cases; it is not an end-to-end device performance benchmark.

## NEON EDEN local progression reward bounds

Global-to-local progression benefits are deterministic and capped by the four level thresholds (10, 25, 50 and 80). Material additions must use checked integer arithmetic: negative base amounts and integer overflow are rejected instead of wrapping into negative inventory. The Java JVM contract suite exercises every level from 1 through 100 and both overflow boundaries. This validates the local calculator only; it does not authenticate the upstream global profile.

## Android local save-vault contract

Android local save writes must reject plaintext when its AES-GCM envelope would exceed the same 64 MiB bound enforced during load. Envelope size is computed as a checked long including the fixed header and authentication tag. Save loading must recognize the base, `.bak` and `.new` paths before reporting an empty slot, then let `AtomicFile.openRead()` recover an interrupted-write backup. Save deletion must use `AtomicFile.delete()`, not delete only the base file, so interrupted-write sidecars are not left behind to be recovered later. The JVM suite compiles and executes the actual AndroidLocalSaveVault class against minimal Context, AtomicFile and Keystore test doubles. It covers size limits, recovery and deletion behavior; this platform simulation is not a substitute for Android device/instrumentation testing.

## NEON EDEN global-profession unlock matrix

The local job unlock table must match the global profession and level contract for every job, not just hand-picked examples. The regression test enumerates six professions, all global levels 1–100, zero or one boss win, and every local job type; it also verifies unlocked-job counts, blueprint tier caps, and that no combination grants world-asset minting rights.

## NEON EDEN per-job resource attribution

Every completed dispatch must award the resource configured for the completed job, not the newly selected next job. The regression suite starts and claims all ten job types, checks resource IDs and base quantities plus progression bonus, and deliberately changes the next job to catch reward-attribution regressions.

## NEON EDEN local-to-world trust boundary

The local save trust boundary is exhaustive, not a short list of hand-picked examples. Every `HybridWorldBoundary.DataType` enum member must have exactly one declared domain; only `COSMETIC_PREFERENCE` may sync from local storage, while canonical World assets require the authoritative service and cannot be minted from a local save. The JVM suite iterates the complete enum and rejects null types. The Android vault itself is exercised against JVM platform-contract test doubles, including concurrent read/write/delete stress; its production implementation serializes IO because Android AtomicFile provides no locking. Real Android Keystore/AtomicFile device behavior still requires platform instrumentation.

## NEON EDEN save-envelope authenticity

A save sequence read directly from the header is untrusted until authenticated decryption completes. The AES-GCM contract covers the sequence as associated data; the nonce, ciphertext and structural length must also reject tampering. The JVM contract suite deliberately mutates each field and verifies authentication/decode failure. This protects integrity, not freshness: replaying an older valid encrypted save remains possible and must never affect online assets.

## NEON EDEN gameplay output validity

Every gameplay mutation must accept only a valid current state and must return either an unchanged rejection or a result that still satisfies `validate_state`. Persistent currency, inventory, reputation and relationship counters saturate at the defined safe maximum; XP and level remain within supported save-schema bounds; game-day progression uses the same cap. The property suite exercises action rewards at their upper boundaries and checks that every successful output remains save-valid. Every gameplay state change—including NPC conversation time/affinity and direct clock advancement—must validate the current state first. Saving an invalid in-memory state must fail before writing. Full inventory or insufficient wallet headroom must reject an action before consuming energy/items, and returned reward amounts must report actual credited amounts after caps.
## Context budget and evidence

python3 peanuts/scripts/agent_context_audit.py --check validates this policy. --json inventories every Markdown file, its load tier, exact duplicate groups and the newest section size in rolling handovers. The byte count is exact; bytes divided by four is only a rough token estimate, not a model tokenizer measurement.

A document earns startup context only when it contains a rule that affects almost every task and cannot yet be enforced elsewhere. Otherwise it is task-scoped, searchable or historical. Any move from startup to on-demand must keep a working route to the information and pass audit tests.
