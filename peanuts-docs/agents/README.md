# Peanuts Native agent task router

Read AGENTS.md first. This is a route map, not a second rulebook. Load only the guide for the active task; do not preload all guides, generated indexes or the reference library.

| Task | Read |
|---|---|
| Extract and map a new title's files | [01-extract.md](01-extract.md) |
| Inspect an unfamiliar title before changing code | [02-survey.md](02-survey.md) |
| Get a title to boot and reach its frame loop | [03-bringup.md](03-bringup.md) |
| Diagnose rendering, shader or Vulkan issues | [04-graphics.md](04-graphics.md) |
| Investigate a crash, hang, memory or timing problem | [05-debugging.md](05-debugging.md) |
| Build, test and measure a change | [06-dev-loop.md](06-dev-loop.md) |
| Review a pull request | [07-pr-review.md](07-pr-review.md) |
| Add a supported game / prepare its contribution | [08-new-game-pr.md](08-new-game-pr.md) |

## Search-only indexes

- [symptoms.md](symptoms.md) — search the exact error or observed symptom. Generated; do not preload.
- [game-patches.md](game-patches.md) — search the title ID, build ID or patch name. Generated; do not preload.

## Evidence and source of truth

A guide describes workflow; executable source, tests, profile data and current CI results are authoritative for current behavior. For mechanical PR rules run python3 peanuts/scripts/pr_ready.py and the relevant checks. Architecture boundaries: [project/ARCHITECTURE.md](../project/ARCHITECTURE.md). For title-specific observations, read only that title's game note.

docs/agents/ is inherited nxnative / Apple / Metal material. It is not the default Android/Vulkan guide. Read it only for that legacy path.
