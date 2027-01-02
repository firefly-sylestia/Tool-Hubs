# Fancy

Fancy is a clean clipboard history for Android: copied text, links and photos stay on the phone,
ready to copy again, share, add to a note, or pin for later.

## What it does

- **History** — every clip is saved locally with its type (text, link or photo) and time. Text is
  clipped to five lines and never overflows its card; links get a one-tap chip that opens the
  browser.
- **Clipboard photos** — a copied image is decoded and stored as a JPEG in Fancy's private app
  storage, shown as a thumbnail, and can be copied back, shared or added to a note.
- **Pinning** — pin any clip from the card, the detail sheet, or by swiping right. Pinned clips sit
  at the top of History and get their own **Pinned** tab. Swipe left on a clip to delete it.
- **Search and filters** — search clips and links, and filter History by All, Links or Photos.
- **Share and add to a note** — share a clip with any app, or send it through the system share
  sheet titled "Add to note" so a notes app can take it. Shared text and photos sent *to* Fancy are
  saved as new clips.
- **Detail sheet** — tap any clip to see the full text, full photo, link and every action.
- **Gesture actions** — swipe rows left to delete, right to pin/unpin, with a haptic tick when the
  action arms and a spring back if it is not taken.
- **Intro, settings and status checker** — a four-page intro runs on first launch; Settings has the
  auto-capture switch, a status check for every capture path, storage cleanup with confirmation,
  replay intro and the version. Fancy requests no dangerous permissions.

## How Android lets Fancy capture the clipboard

Android 10 and later only allow the **focused app** (or the default keyboard) to read the clipboard.
A background service or overlay cannot. Fancy is honest about this and uses the three paths Android
allows:

1. **On open or resume** — Fancy reads the clipboard when you open it and while it is in front
   (with a clipboard listener), so anything copied before or during use is saved.
2. **Quick Settings tile** — add the Fancy tile in Quick Settings. Tapping it opens an invisible
   one-shot activity for a moment, saves the current clipboard and closes with a toast.
3. **Share target** — share text or a photo from any app to Fancy.

The tile needs Android 13+ (`TileService`), the share target works on all supported versions.
Auto-capture can be turned off in Settings; the tile and share target always work.

## Storage and privacy

- Clips live in private SharedPreferences (`fancy_clips`); photos live in
  `filesDir/clip_images` and unreferenced photos are pruned when the history is saved.
- Photos are shared or copied through `FileProvider` with authority `${applicationId}.files`, and
  Fancy skips its own copies so they do not loop back into the history as new clips.
- Nothing leaves the phone.

## Design

Clean iOS-style light and dark palettes with an indigo accent, solid fills and soft elevation
shadows only — no gradients, no hard borders, no coloured strokes. Cards, buttons, fields and the
tab bar use the same solid surface/fill contrast so every control has a clear edge without a border.
All UI is Compose + Material 3 from `gradle/libs.versions.toml`.

## Build

```bash
gradle :tools:fancy:assembleRelease
gradle :tools:fancy:assembleDebug
```

As with the other tools, CI (`.github/workflows/android.yml`) is the compiler for this module.
