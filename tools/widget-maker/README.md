# Widget Maker

## Cascade .casw support

- Open a `.casw` file (a ZIP bundle) or a supported JSON widget ZIP.
- Reads the Cascade `manifest.json`, `widget.html`, `widget.css`, `widget.js`, and `inputs.json` bundle structure.
- Recognises the Mono Glass Music Player layout and creates a native Android 4×2-style music widget.
- Cascade HTML/CSS are translated into a native monochrome Glance layout; imported JavaScript is never executed.
- Uses Android's active MediaSession for track title, artist, player package, play/pause, previous and next.
- Enable **Widget Maker music controls** in Android Notification access settings to allow media-session discovery.
- Home-screen placement uses Android's native pin-widget confirmation.

## Compatibility limits

The Cascade queue is a manual mirror of track names. Android's public MediaSession API does not provide a reliable universal play-track-by-title operation, so queue row selection is not yet supported. Album-art rendering and live progress binding are also not yet implemented in this adapter.

## Security

ZIP entries are read in memory, never extracted to shared storage. Entry count, per-entry size, total uncompressed size, archive paths, manifest format, and bundle version are validated. Imported JavaScript is inert data.
