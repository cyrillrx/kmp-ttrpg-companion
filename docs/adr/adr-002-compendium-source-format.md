# ADR-002: Compendium Source Format: YAML per Entity with Markdown Descriptions

**Status**: Accepted, amended 2026-12-15 (subtype casing)  
**Date**: 2026-05-04  
**Context**: Improving contributor ergonomics before the compendium editing tool is built.

## 1. One YAML File per Entity

### Decision

The compendium source switches from three monolithic JSON files to **one YAML file per entity**, organized in typed subdirectories:

```
data/compendium/
  spells/
    fireball.yaml
    acid-splash.yaml
  monsters/
    goblin.yaml
    aarakocra-aeromancer.yaml
  magical-items/
    adamantine-armor.yaml
  pc-presets/
    aldus-brightmantle.yaml
  npc-presets/
    innkeeper.yaml
```

A **build script** (`data/scripts/build_compendium.py`) aggregates these files back into the three JSON files consumed by the KMP app and the Rust server. The JSON files remain in the repository as generated artifacts so that the app and server require no changes.

### Field naming

YAML keys use **camelCase**, identical to the JSON output, to keep a 1:1 mapping and avoid translation errors in the build script.

### Subtype casing

Subtypes were ingested with the casing of their source book: capitalized in English (`Goblinoid`), mixed in French, so the same field read differently across entities and locales.

Every `translations.{locale}.subtype` is written in **lowercase in every locale**, as the word reads mid-sentence in plain prose (`goblinoid`, `gobelinoïde`, `shield`, `bouclier`), unless it is a proper noun. The client capitalizes it where it starts a line.

- **Game-agnostic**: the compendium is meant to host several rule systems (PRD-000), so its casing does not follow the editorial style of any one book or publisher. One rule holds for every locale and every system.
- **Lossless**: capitalizing a lowercase word for display is mechanical; recovering the lowercase form of a capitalized word is not, since a proper noun cannot be told from a common one.

**Casing per locale** (capitalized in English, mid-sentence case in French). Rejected: it follows each publisher's style, so every new locale or rule system would bring its own rule.

### Rationale

- **Git ergonomics**: adding or editing an entity produces a diff scoped to a single file. Merge conflicts on the monolithic JSON files were a persistent friction point.
- **Discoverability**: `find data/compendium/spells/ -name "*.yaml"` lists every spell. Searching within a 3 MB JSON file is not.
- **Tool-readiness**: one file per entity is the natural unit for a future CRUD editing tool.
- **YAML over JSON**: YAML supports multiline strings natively (via `|` block scalar), which is essential for readable Markdown descriptions. Comments are also supported for contributor notes.

## 2. Description Format — GitHub Flavored Markdown

### Decision (current)

Description fields use **GitHub Flavored Markdown (GFM)** in the YAML source files. The build script aggregates them unchanged. The Compose renderer (`MarkdownText`) renders GFM directly.

### Rationale

- GFM tables are significantly easier to read and edit than HTML tables.
- The `MarkdownText` cross-platform renderer (introduced in Phase 2) handles GFM natively.
- Round-trip fidelity (YAML → JSON) is exact; no conversion is needed.

## 3. Build Pipeline

### Decision

```
data/compendium/{type}/*.yaml
    ↓  data/scripts/build_compendium.py
data/compendium/{spells,monsters,magical-items,pc-presets,npc-presets}.json   ← generated, do not edit
    ↓  symlinks
app/shared/ui/src/commonMain/composeResources/files/
```

The build script supports three modes:

| Command                                            | Effect                                                                                       |
|----------------------------------------------------|----------------------------------------------------------------------------------------------|
| `python3 data/scripts/build_compendium.py`         | Aggregate YAML → JSON (default build)                                                        |
| `python3 data/scripts/build_compendium.py --fmt`   | Reformat YAML files in place (block scalar style for descriptions, one line per plain value) |
| `python3 data/scripts/build_compendium.py --check` | CI mode: verify committed JSON matches YAML source; exits 1 if not                           |

A CI workflow (`.github/workflows/ci-compendium.yml`) runs the build script on every PR that touches `data/compendium/**/*.yaml` and verifies that the committed JSON files are up to date.

The JSON files in `app/shared/ui/src/commonMain/composeResources/files/` are **symlinks** to `data/compendium/*.json`. Writing to `data/compendium/spells.json` automatically updates the app resources: no copy step is needed. Do not replace these symlinks with regular files.

A migration script (`scripts/migrate_json_to_yaml.py`) handles the one-time conversion from the current JSON format to the new YAML source files. Descriptions are carried over as-is (HTML) — see §2.

### Rationale

- Keeping the generated JSON in the repo means zero changes to consumers (KMP app, Rust server).
- CI enforcement prevents contributors from forgetting to run the build step.
- The migration script is retained in the repository for traceability, even after it has been run.

## 4. Consequences

### Positive

- Editing a single entity no longer requires locating it inside a large file.
- The future editing tool can read/write individual YAML files without loading the entire compendium.
- Phase 2: descriptions in GFM Markdown will make tables human-readable and editable directly in source.

### Negative / Trade-offs

- A build step is now required before the app or server can pick up data changes. CI enforces this.
- Every consumer that shows a subtype at the start of a line must capitalize it: the servers return it as stored, in lowercase.
- The HTML → Markdown migration is automated but not perfect; manual review of a sample set is required after running the migration script.
- The Compose renderer does not yet render GFM tables. This is addressed in Phase 2 (separate feature branch `feat/compose-markdown-renderer`).

### Out of Scope

- Cross-entity linking — tracked in a future ADR.
- User-authored notes (lore, session logs, character annotations) — separate feature (PRD-004).
- The Compose Markdown renderer update — separate feature branch (`feat/compose-markdown-renderer`).
