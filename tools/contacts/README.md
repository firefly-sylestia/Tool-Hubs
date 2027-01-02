# Contacts

A simple contacts app for the phone's real contacts, in a clean iOS-style look: solid grouped
surfaces with soft elevation shadows, filled fields and capsule buttons.

## What it does

- **Contacts** — reads the phone's contacts through `ContactsContract`, sorted with A–Z section
  headers, search by name, number or email, and a Favourites tab.
- **Add and edit** — name, company, multiple phone numbers and email addresses, and a favourite
  switch. Changes are written back to the phone's contacts.
- **Hold to copy** — hold a contact row or any phone/email line to copy it to the clipboard. Tap a
  number to open the dialer and hold it to copy.
- **Actions** — Call (opens the dialer), WhatsApp (`wa.me`), Message, Email, Share (vCard text),
  Copy number and Copy email. The main ones sit in the quick-action row; the full list is in the
  action sheet behind the ··· button.
- **Gestures** — swipe a contact left to move it to the Graveyard, swipe right to favourite or
  unfavourite it, with a haptic tick when the action arms and a spring back if it is not taken.
- **Graveyard** — deleting a contact moves it out of the main list and into the Graveyard tab
  instead of erasing it. Every field is kept in local storage, so you can still call, WhatsApp,
  share or copy a number/email from the Graveyard. Swipe right to restore, swipe left to delete
  forever; the whole Graveyard can be emptied with a confirmation. A short "Undo" snackbar appears
  right after a move.
- **Backup** — export the contacts and Graveyard to a JSON file and import one back, through the
  system file picker. Import adds contacts and merges Graveyard entries by their entry id.
- **Introduced onboarding and Settings** — a three-page intro runs on first launch. Settings holds
  the permission checker (live Allowed/Needed status for read and edit access with Allow and App
  settings buttons), backup export/import, replay intro and the app version.

## Permissions

- `READ_CONTACTS` — list the phone's contacts.
- `WRITE_CONTACTS` — add, edit, star, move to the Graveyard and restore contacts.

Both are requested at runtime from the intro, the permission gate on the Contacts tab, or the
permission checker in Settings. The Graveyard stays readable even if access is later refused.

## Design

The palette and components follow a clean iOS look: grouped background `#F2F2F7` (black at night),
white cards (`#1C1C1E` dark) with soft elevation shadows, soft fills (`#E9E9EF`/`#2C2C2E`) for
fields and secondary buttons, a blue accent (`#007AFF`/`#0A84FF`) and solid capsule buttons. No
gradients, no rim strokes and no coloured borders; every row and button gets its edge from fill
contrast and elevation. Cards and buttons scale slightly on press, tab icons morph between outline
and filled, and the copy button morphs into a check mark. No extra UI library is added; everything
is Compose + Material 3 from `gradle/libs.versions.toml`.

## Limits

- Synced contacts are edited on their first raw contact, preferring a local account-less one
  created by this app.
- WhatsApp uses `wa.me` and needs WhatsApp or a browser to answer the link; it cannot read the
  phone's saved WhatsApp state.
- Import adds contacts rather than merging them with existing phone contacts.
- No contact photos or sync-account picker yet.

## Build

```bash
gradle :tools:contacts:assembleRelease
gradle :tools:contacts:assembleDebug
```

As with the other tools, CI (`.github/workflows/android.yml`) is the compiler for this module.
