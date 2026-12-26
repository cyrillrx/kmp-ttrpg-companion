# Prioritization Context

The project-specific input of the [Backlog Prioritization](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/backlog-prioritization.md) ranking: who uses the app and how much of it, which the code cannot tell. Update it when usage changes.

## Users

The app is in a closed test on Google Play, used by a small group of friends and family who play tabletop RPGs, as players and as game masters in about equal parts. There is no public release and no installed base to migrate (see [PRD-000](prd/prd-000-vision.md)).

## Reach per area

| Area                       | Reach | Why                                                                                |
|----------------------------|-------|------------------------------------------------------------------------------------|
| Compendium                 | 10    | Spells, items, bestiary, filters and detail pages: every tester uses it            |
| Character sheets           | 6     | Players use their own sheet; game masters mostly use the presets for NPCs          |
| Collections                | 5     | Used, but not by everyone                                                          |
| Home, settings, navigation | 10    | On every path                                                                      |
| Android build and release  | 10    | Every tester installs the Android app                                              |
| Campaigns                  | 1     | Phase 6 not built; a future campaign feature counts 5, as half the users run games |
| Notes, generators          | 1     | Not built; a future feature counts 5                                               |
| Dice roller                | 1     | Built, but nobody uses it                                                          |
| Desktop app                | 1     | No tester runs it                                                                  |
| iOS app                    | 1     | Not distributed                                                                    |

Most testers read the app in French: a French wording or casing defect takes the reach of the whole area it appears in, not a share of it.

## What weighs on severity

Read when a ticket's `severity:*` label is set, not at ranking time.

- No installed base: a local data loss on an upgrade weighs less than it would in production, but losing a tester's characters or collections is still felt.
- Screen reader support is a nit here; font size and touch targets are real defects.
- Windows 10 and older are not supported.

## Where the backlog lives

- Roadmap: [`docs/roadmap.md`](roadmap.md). A roadmap item has no issue.
- Tickets: the GitHub issues of this repository, labelled per [Issue Labels](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/issue-labels.md).
- Ranking: `docs/backlog-priorities.md`, written by each ranking.
