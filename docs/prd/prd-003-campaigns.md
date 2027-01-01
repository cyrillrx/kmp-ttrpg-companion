# PRD-003: Campaigns

**Status**: Draft  
**Version**: 0.4  
**Last updated**: 2027-01-01

## Overview

The Campaign module allows a GM to create and manage a campaign, attach resources (characters, monsters, notes), and (when online) share the campaign with players with granular access control.

A campaign is not only the GM's: a player can create one to keep their own notes on a campaign they play in, such as what the party has understood of an investigation.

## Goals

- Give GMs a central workspace to organize everything related to a campaign.
- Allow attaching and navigating all campaign resources from a single screen.
- Enable sharing a campaign with players and controlling their level of access.
- Allow GMs to keep some notes and resources secret from players.

## User Stories

| As a…  | I want to…                                                             | So that…                                                              |
|--------|------------------------------------------------------------------------|-----------------------------------------------------------------------|
| GM     | Create a campaign with a name and description                          | I have a central place to organize my session content                 |
| GM     | Edit and delete my campaigns                                           | I can keep my campaign list clean                                     |
| GM     | Attach characters, NPCs, and monsters to a campaign                    | I can access all relevant entities quickly during play                |
| GM     | Share a link to invite other users as players to a campaign _(Online)_ | My players can access their characters and campaign info              |
| GM     | Share a link to invite other users as co-GMs to a campaign _(Online)_  | I can share campaign management responsibilities                      |
| GM     | Promote a player to co-GM _(Online)_                                   | I can elevate a trusted player to help manage the campaign            |
| Player | View a campaign I've been invited to _(Online)_                        | I can see campaign info and my character sheet                        |
| GM     | Give an item to a player by adding it to their inventory _(Future)_    | I can reward loot without requiring manual entry on the player's side |
| User   | Create a campaign by giving it a name _(Phase 0)_                      | I can attach my notes to it before the rest of the module exists      |
| User   | Attach notes to a campaign _(Phase 0)_                                 | I can track what happened in previous sessions                        |
| User   | Keep my own notes on a campaign I play in _(Phase 0)_                  | I can track what my character has understood                          |
| GM     | Mark a note or resource as Secret _(Future)_                           | Players cannot see it until I choose to reveal it                     |
| GM     | Organize notes and resources into folders _(Future)_                   | I can separate secret GM content from player-facing content           |
| GM     | Reveal a secret note or resource to players _(Future)_                 | I can progressively share information as the story unfolds            |
| Player | See only the notes and resources the GM has made visible _(Future)_    | I only discover what my character would know                          |
| Player | Share notes with the other players _(Online)_                          | The party builds its understanding of the story together              |

## Functional Requirements

### Phase 0: Minimal campaign, with the Notes module

Notes are defined as standalone entities in [PRD-004: Notes](prd-004-notes.md). They do not wait for the campaign MVP: they attach to a minimal campaign, which ships with the Notes module (its Phase 3). Phase 1 extends this campaign; it does not replace it.

- [ ] Create, rename, and delete a campaign holding only a name. Any user can create one, GM or player, and is its GM (owner), as in every campaign.
- [ ] List all campaigns owned by the user.
- [ ] Attach/detach an existing note to a campaign.
- [ ] List all notes attached to the campaign, sorted by last modified date.
- [ ] Notes remain in the user's personal library even when detached from a campaign, or when the campaign is deleted.

### Phase 1: MVP (Offline)

Character sheets come first, including their attached collections; the campaign MVP starts once they are complete.

**Campaign CRUD**
- [ ] Add a description and a game system (e.g. D&D 5e) to the Phase 0 campaign.

**Attached Resources**
- [ ] Attach/detach character sheets (PCs and NPCs) from the campaign roster.
- [ ] View the list of attached characters directly from the campaign detail screen.
- [ ] Attach creatures from the compendium, the same way collections attach to a character (the same PRD to write as the collections attached to the character). Like the whole MVP, it waits for those collections.

**Dice Rolls**
- [ ] A roll made within a campaign belongs to that campaign, even if its character later leaves it; the campaign shows only its own rolls.
- [ ] The standalone dice roller ([PRD-006](prd-006-dice.md)) keeps the rolls made outside any campaign.

### Online: sync and sharing

This phase is online: like every online feature, it lands once its local counterpart exists (see [PRD-000](prd-000-vision.md)).

**Sharing & Access Control**

Every GM right below also applies to co-GMs unless stated otherwise. Two costs follow from these rules: a forwarded invitation admits whoever uses it first, with its role, instead of the person it was meant for; that person notices when it no longer works, but nobody is told when someone joins yet, so the GM spots an intruder only by checking the member list; and a co-GM can demote or revoke another co-GM, including one the owner promoted. Together, a forwarded co-GM invitation hands a stranger the GM's rights, short of deleting the campaign or removing the owner; this risk is accepted for a table of people who know each other (see Out of Scope). A forwarded GM invitation goes further: it hands a stranger the campaign itself, and the previous owner, now a Player, cannot take it back. Only the owner can share one, and like any invitation it can be revoked until used and expires after 7 days; the same acceptance applies.

Campaign roles and their permissions:

| Role           | How assigned                                                            | Access                                                                                           |
|----------------|-------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|
| **GM** (owner) | Creates the campaign, or accepts a GM invitation                        | Full access: edit campaign, notes, roster, secret folders, manage all members                    |
| **Co-GM**      | Invited directly as co-GM, or promoted from Player by the GM or a co-GM | Same access as GM, except cannot delete the campaign or remove the owner                         |
| **Player**     | Invited by the GM or a co-GM                                            | Read-only access to visible content; can create and edit own PC sheet(s), and the players' notes |

- Any user can create a campaign; the creator is automatically the **GM** (owner).
- The GM and co-GMs can invite users as Players or co-GMs by sharing an invitation, as a link or its QR code. An invitation is single-use: it admits one person, with the role it carries, and stays valid for 7 days.
- The owner can also share a GM invitation, which hands the ownership over: whoever accepts it becomes the GM (owner), and the previous owner becomes a Player. A player who created the campaign to keep their notes invites the actual GM this way; the notes they attached become the players' notes.
- Whoever can invite can revoke an invitation before it is used.
- These invitation rules are shared with family-planner, the author's other app ([PRD-001](https://github.com/cyrillrx/family-planner/blob/main/docs/prd/prd-001-group-and-synchronization.md)). Each app keeps its own roles. A change to these rules is decided for both apps, or the PRD of the app that departs from them says so.
- The GM and co-GMs can promote any Player to co-GM, or demote a co-GM back to Player.
- The GM and co-GMs can revoke any member's access at any time, except the owner's.
- Sync all campaign data (notes, roles) across devices in real time.

**Notes, until Secret Folders exist**
- A note attached to the campaign by a Player is visible to, and editable by, every Player and the GM side (the GM and co-GMs).
- A note attached to the campaign by the GM side is visible to the GM side only. Until Secret Folders exist, the GM side therefore cannot show a note to the players: a clue is revealed at the table, which is accepted for now.
- A note that is not attached to the campaign stays private to its author.
- Every Player and the GM side can edit the same note, without real-time collaborative editing (see Out of Scope): two edits made on different devices conflict, and their resolution must lose neither ([PRD-000](prd-000-vision.md), data safety).
- When a user joins an online campaign, with whatever role their invitation carries, they choose which of the campaigns they created on their own to merge into it, or none. The notes of the merged campaign move to the joined campaign as notes attached by that member, under the rules above, and the emptied campaign is deleted. The merge exposes those notes to the table: detaching one later makes it private again, but whoever could see it has already seen it.

**Secret Folders (Future)**
- Notes and resources can be organized into folders with a visibility setting: **Secret** (GM and co-GMs only) or **Visible** (all campaign members).
- The GM can toggle the visibility of any folder or item at any time, except that a note attached by a Player always stays visible to its author.
- Secret content is completely hidden from Players: they cannot see its existence.
- By default, notes and resources newly created by the GM side are **Secret**. A note attached by a Player is **Visible** by default.

**Item Assignment (Future)**
- The GM can assign an item from the Item catalog (or a custom item) directly to a Player's inventory, through the collections attached to the character ([PRD-002](prd-002-character-sheet.md), PRD to write). A custom item depends on sharing custom entries with other players; until then, only compendium items can be assigned. Mundane equipment follows the open question of PRD-002, and currency is out of scope for assignment.
- The Player receives a notification and the item appears in their character sheet's inventory.
- The GM can optionally add a note when assigning the item (e.g. "Found in the chest in room 4").

**Notifications (future consideration)**
- Notify those who can invite (the GM and co-GMs) when someone joins the campaign through an invitation.

## Non-Functional Requirements

- A campaign and all its notes must remain accessible offline after the initial sync.
- Deleting a campaign must not delete the attached character sheets (they remain in the user's personal library).
- Access control changes must propagate to other devices within a reasonable time (target: < 60 seconds).

## Out of Scope

- Real-time collaborative editing of notes (e.g. Google Docs-style concurrent editing).
- In-app map or encounter board tools.
- Campaign templates or pre-built adventure modules.
- Inviting by username or email: a link or a QR code is much simpler and avoids depending on contacts, on sending emails and on searching the user base.
- A reusable group link, one per role, for now: one link for the whole table is handier, but it admits anyone without a trace, so it waits for the join notification. It can be added later next to single-use invitations without changing them.
- GM approval of each join: an extra step for a table of people who know each other; expiry and revocation bound the risk instead.
- Reserving the management of co-GMs to the owner: co-GMs share the GM's rights within a group that trusts each other.

## Open Questions

- Should the campaign detail show a combined activity feed (notes + roster changes)?
- What happens to a shared campaign when the owning GM deletes their account?
- Does the roll history cap (500 rolls, [PRD-006](prd-006-dice.md)) apply per campaign or across all rolls?
- Should notes support rich text formatting (markdown, bold, lists) or plain text only? **Settled** in [PRD-004](prd-004-notes.md) v0.3: a Markdown body, typed as plain text.
