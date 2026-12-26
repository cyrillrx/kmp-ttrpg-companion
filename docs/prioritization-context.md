# Prioritization Context

The project-specific input of the [Backlog Prioritization](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/backlog-prioritization.md) ranking: who uses the app and how much of it, which the code cannot tell. Review it at each release, and update it when usage changes.

## Users

Two users today, both on Android: one player and one game master. More friends will join before a store release. The app reaches them through Google Play internal testing; desktop packages are also published on the GitHub Release, and iOS is not distributed (see [Release](release.md)). There is no public release.

## Reach per area

| Area                       | Reach | Why                                                                                                                  |
|----------------------------|-------|----------------------------------------------------------------------------------------------------------------------|
| Compendium                 | 10    | Spells, items, bestiary, filters and detail pages: every user reads it                                               |
| Character sheets           | 10    | The player for their character and companions, the game master for NPCs, with several sheets open in a session       |
| Collections                | 10    | The game master for spell and reference lists, the player for their spells, inventory and level-up preparation       |
| Home, settings, navigation | 10    | On every path                                                                                                        |
| Android build and release  | 10    | Every user installs the Android app                                                                                  |
| Campaigns                  | 0     | List, create and placeholder detail screens, not used; a real campaign feature counts 5, as half the users run games |
| Notes                      | 0     | Not built; a future notes feature counts 10, open to every user                                                      |
| Generators                 | 0     | Not built; a future generator counts 5, a game master tool                                                           |
| Dice roller                | 0     | The roller screen and its history, not used; the dice rolled from a sheet count under Character sheets               |
| Desktop app                | 0     | No user runs it                                                                                                      |
| iOS app                    | 0     | Not distributed                                                                                                      |

An online feature (accounts, sync, sharing) takes the reach of the area it extends; one every user goes through, such as signing in, counts 10.

Both users read the app in French: the French locale does not reduce an item's share, so a French wording or casing defect counts every user of the path it is on.

## What weighs on severity

Read when a ticket's `severity:*` label is set, not at ranking time.

- No public release: a local data loss on an upgrade weighs less than it would in production, but losing a tester's characters or collections is still felt.
- Screen reader support is a nit here; font size and touch targets are real defects.
- Windows 10 and older are not supported.

## Where the backlog lives

- Roadmap: [`docs/roadmap.md`](roadmap.md). A roadmap item has no issue.
- Tickets: the GitHub issues of this repository, labelled per [Issue Labels](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/issue-labels.md).
