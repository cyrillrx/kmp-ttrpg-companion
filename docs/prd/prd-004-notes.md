# PRD-004: Notes

**Status**: Draft  
**Version**: 0.3  
**Last updated**: 2026-12-26

## Overview

The Notes module allows users to create, browse, search, and manage free-form personal notes. It is **game-system-agnostic** and follows the same list/detail/CRUD pattern as the reference data modules ([PRD-001: Reference Data](prd-001-reference-data.md)).

Beyond session notes, it is meant to hold a campaign's knowledge base: the people, places and clues of an investigation, whether the user is the GM or a player writing down what the party has understood. Free tags sort the notes, and references between notes connect them.

Notes do not wait for the full Campaign module: they attach to a minimal campaign, a name and an id, which [PRD-003: Campaigns](prd-003-campaigns.md) extends later.

The Notes module also serves as the foundation for the Generators module ([PRD-005](prd-005-generators.md)): generated content (NPCs, names, plants, etc.) is saved as notes and managed through the same pattern.

## Goals

- Provide a simple, fast note-taking tool usable during any session, regardless of game system.
- Let users build a connected knowledge base for a campaign (people, places, clues) without a dedicated model per kind of note.
- Keep notes fully accessible offline.
- Establish the base list/search/CRUD pattern reused by the Generators module.

## User Stories

| As a… | I want to…                                                       | So that…                                                         |
|-------|------------------------------------------------------------------|------------------------------------------------------------------|
| User  | Create a note with a title and body                              | I can write down anything relevant to my session                 |
| User  | Browse and search my notes                                       | I can quickly find a note I wrote previously                     |
| User  | Edit a note                                                      | I can update or correct its content                              |
| User  | Delete a note                                                    | I can remove notes I no longer need                              |
| User  | Tag a note with free tags (e.g. Person, Place, Clue, Suspect)    | I can sort my notes the way my campaign needs                    |
| User  | Filter my notes by tag                                           | I can list every suspect, or every place, in one go              |

**Phase 3: Campaign integration (see PRD-003)**

| As a… | I want to…                                    | So that…                                                      |
|-------|-----------------------------------------------|---------------------------------------------------------------|
| User  | Create a campaign by giving it a name         | I can gather my notes about a campaign before anything else   |
| User  | Attach a note to a campaign                   | I can organise session notes within their campaign context    |
| User  | Detach a note from a campaign                 | The note returns to my personal library without being deleted |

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

Tags replace lists because a note is content the user writes: it can carry its own tags, so it knows what it belongs to. A list, where only the list knows its entries, fits the content the user does not control, such as the compendium entries gathered in user collections ([ADR-004](../adr/adr-004-user-collection.md)).

### Phase 3: Campaign integration

- [ ] Create, rename, and delete a minimal campaign: a name and an id, nothing more (see PRD-003).
- [ ] Attach an existing note to a campaign, and detach it.
- [ ] Filter the note list by campaign.
- [ ] Notes remain in the user's personal library even when detached from a campaign, or when their campaign is deleted.

### Phase 4: References

- [ ] Within a note body, reference another note, picked by its title (e.g. `[[Dr Armitage]]`); the reference is a navigable link.
- [ ] A reference points to the note's id, not its title: renaming a note keeps every reference to it working, and shows the new title.
- [ ] A note shows the notes that reference it (backlinks).
- [ ] Reference the other entities (a monster, a character sheet, a spell, an item, etc.), each once its type is available locally; references to synced or shared entities follow the online features.
- [ ] **Visibility consistency**, once secret entities exist (PRD-003, online): a reference to a secret or restricted entity must respect that entity's access rules; users who cannot access the entity should not be able to navigate to it or infer its content from the reference.

## Non-Functional Requirements

- Notes must load and save instantly on-device (no perceptible delay).
- The module must work fully offline.
- Notes, tags and campaigns carry a stable unique id and a last-modified date, so that they can be synced later without a migration of their identity.

## Out of Scope

- A rich text editor (formatting toolbar, WYSIWYG): the body is typed as Markdown.
- A fixed list of note types, and named lists of notes (see Phase 2).
- A state per clue (revealed or not, resolved or not): tags cover it for now; a dedicated visibility comes with secret content ([PRD-003](prd-003-campaigns.md)).
- A graph view of the references: backlinks come first.
- Sharing notes directly between users outside of a campaign context; sharing notes between the players of a campaign is an open question of [PRD-003](prd-003-campaigns.md).

## Open Questions

- Should there be a maximum note length?
