# Prioritization Context

The project-specific input of the [Backlog Prioritization](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/backlog-prioritization.md) ranking: who uses the app and how much of it, which the code cannot tell. Update it when usage changes.

## Users

The app is used by a small group of friends and family who play tabletop RPGs, as players and as game masters in about equal parts. It reaches them through Google Play internal testing; desktop packages are also published on the GitHub Release, and iOS is not distributed (see [Release](release.md)). There is no public release and no installed base to migrate.

## Reach per area

| Area                       | Reach | Why                                                                                                         |
|----------------------------|-------|-------------------------------------------------------------------------------------------------------------|
| Compendium                 | 10    | Spells, items, bestiary, filters and detail pages: every tester uses it                                     |
| Character sheets           | 6     | Every player uses their own sheet, half the users; game masters open the NPC presets now and then           |
| Collections                | 5     | Used, but not by everyone                                                                                   |
| Home, settings, navigation | 10    | On every path                                                                                               |
| Android build and release  | 10    | Every tester installs the Android app                                                                       |
| Campaigns                  | 0     | List and create screens only, reached from Home but not used; Phase 6 counts 5, as half the users run games |
| Notes                      | 0     | Not built; a future notes feature counts 10, open to every user                                             |
| Generators                 | 0     | Not built; a future generator counts 5, a game master tool                                                  |
| Dice roller                | 0     | Built, but nobody uses it                                                                                   |
| Desktop app                | 0     | No tester runs it                                                                                           |
| iOS app                    | 0     | Not distributed                                                                                             |

Most testers read the app in French: the French locale does not reduce an item's share, so a French wording or casing defect counts every user of the path it is on.

## What weighs on severity

Read when a ticket's `severity:*` label is set, not at ranking time.

- No installed base: a local data loss on an upgrade weighs less than it would in production, but losing a tester's characters or collections is still felt.
- Screen reader support is a nit here; font size and touch targets are real defects.
- Windows 10 and older are not supported.

## Where the backlog lives

- Roadmap: [`docs/roadmap.md`](roadmap.md). A roadmap item has no issue.
- Tickets: the GitHub issues of this repository, labelled per [Issue Labels](https://github.com/cyrillrx/coding-conventions/blob/main/collaboration/issue-labels.md).
