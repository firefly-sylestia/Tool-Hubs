# Contacts

A simple contacts app for the phone's real contacts, with a One UI-style layout and Artefact's
liquid-glass look: frosted panels, bright rims, capsule (pill) buttons and springy press feedback.

## What it does

- **Contacts** — reads the phone's contacts through `ContactsContract`, sorted with A–Z section
  headers, search by name, number or email, and a Favourites tab.
- **Add and edit** — name, company, multiple phone numbers and email addresses, and a favourite
  switch. Changes are written back to the phone's contacts.
- **Hold to copy** — hold a contact row or any phone/email line to copy it to the clipboard. In a
  contact's detail screen, tap a number to open the dialer and hold it to copy.
- **Actions** — Call (opens the dialer), Message, Email, WhatsApp (`wa.me`), Share (vCard text),
  Copy number and Copy email. Each action is grouped in the glass bottom sheet behind the ···
  button, and the main ones sit in the quick-action tiles.
- **Graveyard** — deleting a contact moves it out of the main list and into the Graveyard tab
  instead of erasing it. Every field is kept in local storage, so you can still call, WhatsApp,
  share or copy a number/email from the Graveyard. From there you can restore the contact to the
  phone's contacts or delete it forever; the whole Graveyard can also be emptied with a
  confirmation. A short "Undo" snackbar appears right after a move.
- **Delete management** — moving to the Graveyard asks for confirmation, permanent deletion asks
  again, and an empty Graveyard explains where deleted contacts go.

## Permissions

- `READ_CONTACTS` — list the phone's contacts.
- `WRITE_CONTACTS` — add, edit, star, move to the Graveyard and restore contacts.

Both are requested at runtime from the Contacts/Favourites tabs; the Graveyard stays readable even
if access is later refused.

## Design

The palette and components follow Artefact's Clear theme: a soft aurora wall in daylight, midnight
indigo at night, Candy accents (`#0A84FF` Sky, `#FF5B4F` Tomato, and friends) and a frosted glass
surface built from gradients, rim hairlines and shaders-free Compose primitives. No extra UI library
is added; everything is Compose + Material 3 from `gradle/libs.versions.toml`.

## Limits

- Synced contacts are edited on their first raw contact, preferring a local account-less one
  created by this app.
- WhatsApp uses `wa.me` and needs WhatsApp or a browser to answer the link; it cannot read the
  phone's saved WhatsApp state.
- No contact photos or sync-account picker yet.

## Build

```bash
gradle :tools:contacts:assembleRelease
gradle :tools:contacts:assembleDebug
```

As with the other tools, CI (`.github/workflows/android.yml`) is the compiler for this module.
