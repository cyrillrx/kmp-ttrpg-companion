# PRD-004: Notes

**Status**: Draft  
**Version**: 0.3  
**Last updated**: 2027-01-02

## Overview

The Notes module allows users to create, browse, search, and manage free-form personal notes. It is **game-system-agnostic** and follows the same list/detail/CRUD pattern as the reference data modules ([PRD-001: Reference Data](prd-001-reference-data.md)).

Beyond session notes, it is meant to hold a campaign's knowledge base: the people, places and clues of an investigation, whether the user is the GM or a player writing down what the party has understood. Free tags sort the notes, and references between notes connect them.

Notes do not wait for the full Campaign module, which waits for the character sheets: they attach to a minimal campaign, holding a name and its creator's role, which [PRD-003: Campaigns](prd-003-campaigns.md) extends later.

The Notes module also serves as the foundation for the Generators module ([PRD-005](prd-005-generators.md)): generated content (NPCs, names, plants, etc.) is saved as notes and managed through the same pattern.

## Goals

- Provide a simple, fast note-taking tool usable during any session, regardless of game system.
- Let users build a connected knowledge base for a campaign (people, places, clues) without a dedicated model per kind of note.
- Keep notes fully accessible offline.
- Establish the base list/search/CRUD pattern reused by the Generators module.

## User Stories

**Phase 1: MVP (Offline)**

| As a… | I want to…                                                       | So that…                                                         |
|-------|------------------------------------------------------------------|------------------------------------------------------------------|
| User  | Create a note with a title and body                              | I can write down anything relevant to my session                 |
| User  | Browse and search my notes                                       | I can quickly find a note I wrote previously                     |
| User  | Edit a note                                                      | I can update or correct its content                              |
| User  | Delete a note                                                    | I can remove notes I no longer need                              |

**Phase 2: Tags**

| As a… | I want to…                                                       | So that…                                                         |
|-------|------------------------------------------------------------------|------------------------------------------------------------------|
| User  | Tag a note with free tags (e.g. Person, Place, Clue, Suspect)    | I can sort my notes the way my campaign needs                    |
| User  | Filter my notes by tag                                           | I can list every suspect, or every place, in one go              |

**Phase 3: Campaign integration**

Creating a campaign and attaching notes to it are the stories of [PRD-003](prd-003-campaigns.md) (Phase 0).

| As a… | I want to…                  | So that…                                              |
|-------|-----------------------------|-------------------------------------------------------|
| User  | Filter my notes by campaign | I only see the notes of the campaign I am playing now |

**Phase 4: References**

| As a… | I want to…                                                                  | So that…                                                         |
|-------|-----------------------------------------------------------------------------|------------------------------------------------------------------|
| User  | Reference another note from within a note                                   | I can connect a clue to the people and places it involves        |
| User  | See, on a note, every note that references it                               | I can find everything I know about a person or a place           |
| User  | Reference a creature, character, or resource from within a note             | I can build a connected knowledge base for my campaign           |

## Functional Requirements

### Phase 1: MVP (Offline)

- [ ] Create a note with a title and a free-text body.
- [ ] Render the body as Markdown; the user types it as plain text.
- [ ] List all personal notes, sorted by last modified date (most recent first).
- [ ] Full-text search on title and body.
- [ ] Edit and delete notes.
- [ ] Support linking to an external URL as an alternative to a written body (e.g. a Google Doc, Notion page).

### Phase 2: Tags

- [ ] Add free tags to a note, and remove them; a note can carry several tags.
- [ ] Create a tag on the fly while tagging a note.
- [ ] Offer suggested tags (Person, Place, Clue, Session), localized, even before the user has created any; once used, a suggested tag behaves like any other.
- [ ] Filter the note list by one or more tags.
- [ ] Rename or delete a tag across all the notes that carry it.

Tags are the only way to type or group a note: there is no fixed note type next to them, and no named list of notes. A kind of note would become a type of its own only once it needs a behavior a tag cannot give (dedicated fields, a dedicated layout).

Tags describe what a note is. A named list is an object of its own, with a purpose and a life of its own (attached to a character, exported), like a user collection ([ADR-004](../adr/adr-004-user-collection.md); its attachment and export are planned in the [roadmap](../roadmap.md)). Notes need the first; the campaign already covers grouping them for a purpose. The campaign is not a tag either: it is an entity that [PRD-003](prd-003-campaigns.md) extends (description, roster) and that sharing attaches to.

### Phase 3: Campaign integration

The minimal campaign, attaching notes to it, copying them between campaigns, and the visibility field of the note editor are specified in [PRD-003](prd-003-campaigns.md) (Phase 0) and ship with this phase. The note list adds:

- [ ] Filter the note list by campaign.

### Phase 4: References

- [ ] Within a note body, reference another note, picked by its title (e.g. `[[Dr Armitage]]`); the reference is a navigable link.
- [ ] Renaming a note keeps every reference to it working, and shows the new title.
- [ ] A note shows the notes that reference it (backlinks).
- [ ] Reference the other entities (a monster, a character sheet, a spell, an item, etc.), each once its type is available locally; references to synced or shared entities follow the online features.
- [ ] **Visibility consistency**, once visibility takes effect (PRD-003, online): a reference to a GM-only or private entity must respect that entity's access rules; users who cannot access the entity should not be able to navigate to it or infer its content from the reference.

## Non-Functional Requirements

- Notes must load and save instantly on-device (no perceptible delay).
- The module must work fully offline.
- Notes, tags and campaigns can be synced later without changing their identity, so that references and campaign links survive the sync.

## Out of Scope

- A rich text editor (formatting toolbar, WYSIWYG): costly to build on every platform, while the app already renders Markdown; the body is typed as Markdown.
- A fixed list of note types, and named lists of notes (see Phase 2).
- A resolved state per clue: tags cover it for now. Whether a clue is revealed is the note's visibility ([PRD-003](prd-003-campaigns.md), Phase 0).
- Showing a referenced note's content inline: a link keeps the note short to read, and the referenced note is one tap away.
- A graph view of the references: backlinks come first.
- Sharing notes directly between users outside of a campaign context; sharing notes between the players of a campaign is decided in [PRD-003](prd-003-campaigns.md).

## Open Questions

- Should there be a maximum note length?
- Should notes support tags or categories for personal organisation? **Settled** in v0.3: free tags (Phase 2).
- Cross-entity references: simple navigable link or inline display? **Settled** in v0.3: a navigable link (Phase 4).
