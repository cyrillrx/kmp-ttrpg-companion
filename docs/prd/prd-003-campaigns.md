# PRD-003: Campaigns

**Status**: Draft  
**Version**: 0.4  
**Last updated**: 2027-01-02

## Overview

The Campaign module allows a user to create and manage a campaign, attach resources (characters, monsters, notes), and (when online) share the campaign with the table, each note visible to the members its visibility allows.

A campaign is not only the GM's: a player can create one, as a Player, to keep their character and their own notes on a campaign someone else runs, such as what the party has understood of an investigation.

## Goals

- Give GMs a central workspace to organize everything related to a campaign.
- Allow attaching and navigating all campaign resources from a single screen.
- Enable sharing a campaign with players and controlling their level of access.
- Allow GMs to keep some notes and resources secret from players.
- Let a player keep their character and notes on a campaign someone else runs.

## User Stories

**Phase 0: Minimal campaign**

| As a… | I want to…                                                      | So that…                                                                          |
|-------|-----------------------------------------------------------------|-----------------------------------------------------------------------------------|
| User  | Create a campaign by giving it a name, as its GM or as a Player | I can attach my notes to it before the rest of the module exists                  |
| User  | Attach notes to a campaign                                      | I can track what happened in previous sessions                                    |
| User  | Keep my own notes on a campaign I play in                       | I can track what my character has understood                                      |
| User  | Copy a note into another campaign                               | I can reuse a place or an NPC from one campaign in another                        |
| User  | Duplicate a campaign                                            | I can run the same campaign for another group, each group keeping its own version |

**Phase 1: MVP (Offline)**

| As a… | I want to…                                                                | So that…                                               |
|-------|---------------------------------------------------------------------------|--------------------------------------------------------|
| User  | Add a description and a game system to my campaign                        | I have a central place to organize my session content  |
| User  | Attach characters, NPCs, and monsters to a campaign whose roster I manage | I can access all relevant entities quickly during play |
| User  | Copy a character sheet into another campaign                              | I can reuse an NPC in another campaign                 |

**Online**

| As a…  | I want to…                                                  | So that…                                                   |
|--------|-------------------------------------------------------------|------------------------------------------------------------|
| GM     | Share a link to invite other users as players to a campaign | My players can access their characters and campaign info   |
| GM     | Share a link to invite other users as GMs to a campaign     | I can share campaign management responsibilities           |
| GM     | Promote a player to GM                                      | I can elevate a trusted player to help manage the campaign |
| Player | View a campaign I've been invited to                        | I can see campaign info and my character sheet             |
| GM     | Keep a note for the GMs only                                | Players cannot see it until I choose to open it            |
| User   | Keep a note private within a campaign                       | I can write down what only I know                          |
| GM     | Open a GM-only note to every member                         | I can progressively share information as the story unfolds |
| Player | See only the notes open to me                               | I only discover what my character would know               |
| Player | Share notes with the other players                          | The party builds its understanding of the story together   |

**Future**

| As a… | I want to…                                               | So that…                                                              |
|-------|----------------------------------------------------------|-----------------------------------------------------------------------|
| GM    | Give an item to a player by adding it to their inventory | I can reward loot without requiring manual entry on the player's side |
| GM    | Organize notes and resources into folders                | I can separate secret GM content from player-facing content           |
| GM    | Open a GM-only folder or resource to every member        | I reveal a location or a creature when the party meets it             |

## Functional Requirements

### Phase 0: Minimal campaign, with the Notes module

Notes are defined as standalone entities in [PRD-004: Notes](prd-004-notes.md). They do not wait for the campaign MVP: they attach to a minimal campaign, which ships with the Notes module (its Phase 3). Phase 1 extends this campaign; it does not replace it.

- [ ] Create, rename, and delete a campaign holding a name and its creator's role. Any user can create one and chooses their role in it: GM, or Player to keep their character and notes on a campaign someone else runs. The creator is the campaign's owner either way. Offline, the role only decides the default visibility of its creator's notes and which ones they can give (see Online); the rest of it takes effect once the campaign is shared online. The creator can change their role offline, in the campaign's settings, so a wrong choice does not mean recreating the campaign; switching to Player follows the demotion rule (see Online), so, as the only GM, they keep their GM-only notes, made private.
- [ ] List all campaigns owned by the user.
- [ ] Attach/detach an existing note to a campaign. A GM-only note becomes private when attached to a campaign where its owner is not GM, as on a merge (see Online).
- [ ] Give a note its visibility in the note editor, the same offline and online (see Online); it takes effect once the note's campaign is shared.
- [ ] List all notes attached to the campaign, sorted by last modified date.
- [ ] Notes remain in the user's personal library even when detached from a campaign, or when the campaign is deleted.
- [ ] Copy a note into another campaign: the copy is a new note, owned by whoever copies it, keeping the original's visibility under the attach rule, and independent of the original from then on.
- [ ] Duplicate a campaign with its notes, to run it for another group: each note is copied as above, so each group keeps its own version (an NPC can die for one group and not for the other).

### Phase 1: MVP (Offline)

Character sheets come first, including their attached collections; the campaign MVP starts once they are complete.

**Campaign CRUD**
- [ ] Add a description and a game system (e.g. D&D 5e) to the Phase 0 campaign.

**Attached Resources**
- [ ] Attach/detach character sheets (PCs and NPCs) from the campaign roster.
- [ ] View the list of attached characters directly from the campaign detail screen.
- [ ] Copy a character sheet into another campaign's roster, as an independent sheet; duplicating a campaign also copies the sheets of its roster.
- [ ] Attach creatures from the compendium, the same way collections attach to a character (the same PRD to write as the collections attached to the character). Like the whole MVP, it waits for those collections.

**Dice Rolls**
- [ ] A roll made within a campaign belongs to that campaign, even if its character later leaves it; the campaign shows only its own rolls.
- [ ] The standalone dice roller ([PRD-006](prd-006-dice.md)) keeps the rolls made outside any campaign.

### Online: sync and sharing

This phase is online: like every online feature, it lands once its local counterpart exists (see [PRD-000](prd-000-vision.md)).

**Sharing & Access Control**

Two costs follow from these rules: a forwarded invitation admits whoever uses it first, with its role, instead of the person it was meant for; that person notices when it no longer works, but nobody is told when someone joins yet, so a GM spots an intruder only by checking the member list; and a GM can demote or revoke another GM. Together, a forwarded GM invitation hands a stranger every right short of deleting the campaign, removing the owner, or reading others' private notes, including reading, editing and opening every GM-only note, and, by demoting every other GM, owning and deleting them; this risk is accepted for a table of people who know each other (see Out of Scope).

Campaign roles and their permissions:

| Role       | How assigned                                                                                        | Access |
|------------|-----------------------------------------------------------------------------------------------------|---|
| **GM**     | Chose GM when creating the campaign, invited as GM, or promoted from Player by a GM or the owner    | Full access, except others' private notes and the rights of a note's owner (see Notes): edit the campaign, its roster and GM-only notes, manage all members |
| **Player** | Chose Player when creating the campaign, invited as Player, or demoted from GM by a GM or the owner | Read-only access to open content; can create and edit own PC sheet(s), open notes, and private notes |

- [ ] Any user can create a campaign, as its GM or as a Player, and is its **owner**, whatever their role. Only the owner can delete the campaign, and nobody can remove the owner. The owner's role changes like any member's, and the owner can promote or demote anyone, themselves included, so the owner can always give the campaign a GM back.
- [ ] GMs, and the owner whatever their role, can invite users as Players or GMs by sharing an invitation, as a link or its QR code. An invitation is single-use: it admits one person, with the role it carries, and stays valid for 7 days. A player who created the campaign invites the actual GM this way; that GM owns it only once the player leaves, since ownership cannot be handed over otherwise yet; until then, the player can also promote themselves and read the GM-only notes. The GM who creates the campaign and lets the player merge theirs into it (see Notes) avoids both costs.
- [ ] Whoever can invite can revoke an invitation before it is used.
- [ ] These invitation rules are shared with family-planner, the author's other app ([PRD-001](https://github.com/cyrillrx/family-planner/blob/main/docs/prd/prd-001-group-and-synchronization.md)). Each app keeps its own roles. A change to these rules is decided for both apps, or the PRD of the app that departs from them says so.
- [ ] GMs, and the owner whatever their role, can promote any Player to GM, or demote a GM back to Player.
- [ ] GMs, and the owner whatever their role, can revoke any member's access at any time, except the owner's.
- [ ] The owner, whatever their role, also edits the campaign's settings and roster, so a player who created it attaches their own character.
- [ ] An invited Player's character joins the roster when its player shares it with the campaign ([PRD-002](prd-002-character-sheet.md)).
- [ ] Sync all campaign data (notes, roles) across devices in real time.

**Notes**
- [ ] A note has an **owner**, the user who created it, and a visibility, a field of the note editor that its owner sets, offline as well. A note created from a campaign defaults to its owner's role there: **GM only** for a GM, so a prepared twist does not leak, and **Open** for a Player. A note created in the personal library is **Private**, and stays so once attached until its owner opens it:
  - **Open**: every member sees and edits its content.
  - **GM only**: GMs see and edit it. Only an owner who is GM in the note's campaign can choose it: a Player would lose access to their own note.
  - **Private**: only its owner sees and edits it.
- [ ] Only the note's owner detaches or deletes it, or changes its visibility, whatever that visibility is, as long as their role lets them see it.
- [ ] Any GM can also switch a note between GM only and Open, whoever owns it, so an opening made by mistake can be undone and a departed GM's preparations stay in the GMs' hands; only an open note owned by a Player is never hidden by anyone else. Access follows the role, not the ownership, so changing a member's role is enough to change what they see: a GM demoted to Player loses the GM-only notes, like any right handed over with the role: the ownership of those they own passes to the GM who joined first, or, when no other GM is left, stays theirs and the notes become private, so they are never hidden from everyone; they keep their open and private notes. Promoting them again does not give that ownership back, which keeps the rule simple; so a GM can take another GM's notes by demoting them, a cost accepted for a table that trusts each other.
- [ ] A note that is not attached to the campaign stays private to its owner, whatever its visibility.
- [ ] When a member leaves or is revoked, each note they own splits in two, so the table keeps what it knew and the member keeps their work: the campaign keeps its copy, with its visibility, owned by the GM who joined first, or by the member who joined first when no GM is left, so a GM-only note stays with a GM while one is left, and the member keeps theirs in their personal library. A private note leaves with its owner and does not stay in the campaign.
- [ ] When the owner leaves, the ownership of the campaign passes by the same rule: to the GM who joined first, or to the member who joined first when no GM is left, so a campaign always has an owner while it has members. When the owner is its last member, the campaign is marked orphaned, and a later cleanup deletes it.
- [ ] Members who can edit the same note do so without real-time collaborative editing (see Out of Scope): two edits made on different devices conflict, and their resolution must lose neither ([PRD-000](prd-000-vision.md), data safety).
- [ ] When a user joins an online campaign, they choose which of the campaigns they created on their own to merge into it, or none. The notes of the merged campaign move to the joined campaign and keep their visibility, except that a GM-only note becomes private when its owner joins as a Player; the campaign they created stays, with everything else it holds. The merge exposes the open notes to the table, which can also edit them: making one private later hides it again, but whoever could see it has already seen it. The merge is one-way: the notes do not go back to the campaign they came from, which keeps the rule simple.

**Secret Folders (Future)**
- [ ] Notes and resources can be organized into folders. A folder, like a resource other than a note, is **Open** or **GM only**; a resource attached by a GM is GM only by default.
- [ ] A GM can change the visibility of any folder or resource at any time; a note keeps the rules above.
- [ ] GM-only content is completely hidden from Players: they cannot see its existence.

**Item Assignment (Future)**
- [ ] The GM can assign an item from the Item catalog (or a custom item) directly to a Player's inventory, through the collections attached to the character ([PRD-002](prd-002-character-sheet.md), PRD to write). A custom item depends on sharing custom entries with other players; until then, only compendium items can be assigned. Mundane equipment follows the open question of PRD-002, and currency is out of scope for assignment.
- [ ] The Player receives a notification and the item appears in their character sheet's inventory.
- [ ] The GM can optionally add a note when assigning the item (e.g. "Found in the chest in room 4").

**Notifications (future consideration)**
- [ ] Notify those who can invite (the GMs and the owner) when someone joins the campaign through an invitation.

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
- A lead GM above the others: every GM has the same rights within a table that trusts each other; besides the rights of a note's owner, only deleting the campaign, and not being removable, belong to the campaign's owner.
- Handing the ownership over to another member while staying in the campaign: it needs its own rules (what the previous owner keeps, who accepts), and the merge already covers the player-created campaign; later.
- Attaching one note to several campaigns: a shared place (an inn, a temple and its NPCs) is copied into each campaign, and copies keep apart the versions of groups playing the same campaign; a reference to a note left in the library ([PRD-004](prd-004-notes.md), Phase 4) serves only its owner, since such a note stays private. Later, if a single shared version turns out to be needed.
- Finer rights on a note (read-only for the others, or hidden from all but some members): open, GM only and private keep the interface simple for now; finer rights come later, extending the three visibilities rather than replacing them.

## Open Questions

- Should the campaign detail show a combined activity feed (notes + roster changes)?
- What happens to a shared campaign when its owner deletes their account?
- Are the tags of an open note the table's, shared with the note, or each member's own? Shared tags let one member's rename or deletion rewrite the notes of others; tags of one's own do not travel with the note. To settle before the tags of [PRD-004](prd-004-notes.md) (Phase 2) are synced.
- Does the roll history cap (500 rolls, [PRD-006](prd-006-dice.md)) apply per campaign or across all rolls?
- Does a GM-only folder (Secret Folders, Future) hide an open note placed in it, including from the note's owner, or does a note keep its own visibility inside a folder?
- Should notes support rich text formatting (markdown, bold, lists) or plain text only? **Settled** in [PRD-004](prd-004-notes.md) v0.3: a Markdown body, typed as plain text.
