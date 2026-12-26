# Prioritization Context

The project-specific input of the [Backlog Prioritization](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/backlog-prioritization.md) ranking: who uses the app and how much of it, which the code cannot tell. Review it at each release, and update it when usage changes.

## Users

Two users today, both on Android: one player and one game master. More friends will join before a store release. The app reaches them through Google Play internal testing; desktop packages are also published on the GitHub Release, and iOS is not distributed (see [Release](release.md)). There is no public release.

## Reach per area

| Area                       | Reach | Why                                                                                                            |
|----------------------------|-------|----------------------------------------------------------------------------------------------------------------|
| Compendium                 | 10    | Spells, items, bestiary, filters and detail pages: every user reads it                                         |
| Character sheets           | 10    | The player for their character and companions, the game master for NPCs                                        |
| Collections                | 10    | The game master for spell and reference lists, the player for their spells, inventory and level-up preparation |
| Home, settings, navigation | 10    | On every path                                                                                                  |
| Android build and release  | 10    | Every user installs the Android app                                                                            |
| Campaigns                  | 0     | List, create and placeholder detail screens, not used; counts 5 while local (game master only), 10 once shared |
| Notes                      | 0     | Not built; a future notes feature counts 10, open to every user                                                |
| Generators                 | 0     | Not built; a future generator counts 10, open to every user                                                    |
| Dice roller                | 0     | The roller screen and its history, not used; the dice rolled from a sheet count under Character sheets         |
| Desktop app                | 0     | No user runs it                                                                                                |
| iOS app                    | 0     | Not distributed                                                                                                |
| Servers and API tests      | 0     | Not deployed: no user reaches them                                                                             |

Both users read the app in French: the French locale does not reduce an item's share, so a French wording or casing defect counts every user of the path it is on.

## What weighs on severity

- No public release: a local data loss on an upgrade is major, not a blocker.
- Accessibility follows [PRD-000](prd/prd-000-vision.md#non-functional-requirements): a screen reader gap is a nit, a large font or touch target defect keeps its usual level.
- A defect seen only on Windows 10 or older is not one: those versions are not supported.

## Where the backlog lives

- Roadmap: [`docs/roadmap.md`](roadmap.md).
- Tickets: the GitHub issues of this repository, labelled per [Issue Labels](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/issue-labels.md).
