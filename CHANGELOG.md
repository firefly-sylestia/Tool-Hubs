# Changelog

All notable changes to Tool-Hubs are recorded here, newest first.

## [Fancy 0.1.0]

### Added
- New standalone clipboard history app module `:tools:fancy` with an indigo-accented clean iOS-style look, solid fills, soft elevation shadows and no gradients or borders.
- Saves copied text, links and photos locally; links are detected automatically and photos are stored as JPEGs in private app storage.
- History and Pinned tabs, search, All/Links/Photos filters, clip cards with five-line text clamp, link chips, photo thumbnails and a full detail sheet.
- Copy, Share, Add to note and Pin actions on every clip, plus swipe-left to delete and swipe-right to pin with haptic arming and spring-back.
- Invisible Quick Settings tile capture activity and a share target for text and photos, alongside capture on open/resume and a clipboard listener while Fancy is in the foreground.
- Four-page intro, Settings with auto-capture switch, capture status checker, delete unpinned/all with confirmation, replay intro and version display.
- Release APK CI matrix entry for Fancy.

## [Contacts 0.2.0]

### Changed
- Restyled Contacts from the glass look to a clean iOS-style system: solid grouped background, elevated solid cards and rows, filled fields and capsule buttons, no gradients, no rims and no coloured borders.
- Rewrote every screen with soft press-scale feedback, morphing tab and favourite icons, swipe-left Graveyard and swipe-right favourite gestures with haptic arming and indicators.
- Added an animated three-page intro and a Settings screen with a live permission checker, export/import JSON backup for contacts and the Graveyard, replay intro and version display.
- Added a permission gate on the Contacts tab and a solid avatar/initial system for both contacts and Graveyard entries.

## [Contacts 0.1.1]

### Fixed
- Read company names through the Data table so the organization query compiles.
- Treat the avatar colour list and its pair as one `Pair<Color, Color>` type so initials render.

## [Contacts 0.1.0]

### Added
- New standalone Contacts app module with a One UI-style layout and Artefact-inspired liquid-glass palette, panels, rim hairlines and capsule buttons.
- Reads, adds, edits, stars and deletes the phone's real contacts through ContactsContract, with search, A–Z sections and a Favourites tab.
- Hold-to-copy on contact rows and phone/email lines, plus tap-to-call, Message, Email, WhatsApp, Share and Copy actions.
- Graveyard tab: deleted contacts are kept locally with all fields, stay callable, shareable and restorable, and support permanent delete and empty-with-confirmation.
- Confirmations and an Undo snackbar for delete management.

## [Widget Maker 0.1.0]

### Added
- New standalone Android app module with a Compose block editor and live preview.
- Shared JSON block model, local persistence and a Jetpack Glance home-screen widget.
- Initial app-specific feature roadmap and Android release CI matrix entry.


## [Firefly Presence 0.2.1]

### Fixed
- Keep the Activity context for Spotify's first-time authorization view while using the application context for background remote connections.

## [Firefly Presence 0.2.0]

### Added
- Official Spotify Android App Remote SDK integration for the installed Spotify app.
- One-time remote-control authorization UI and local Gradle Client ID configuration.
- Exact-track playback operation with on-demand capability checks and player-state verification.
- Short-lived Spotify remote connections so Spotify owns and maintains its own background playback.
- Documentation for Spotify Free restrictions and developer setup.

## [Firefly Presence 0.1.0]

### Added
- Initial standalone Android app module.
- Amazon Music media-session detection through Android notification-listener access.
- Live track metadata and playback state display.
- Manual Spotify search hand-off with explicit playback/history limitations.
- App-specific setup and permissions documentation.


Network Switcher is the actively developed module. Some earlier release bumps were made without a version-named commit, so the entries below 0.7.1 are reconstructed from commit history and grouped conservatively rather than split into invented version numbers.

Each entry corresponds to the versionName in tools/network-switcher/build.gradle.kts, or — for the desktop launcher — the version in desktop/mc-launcher/package.json.
See CONTRIBUTING.md for how versions are chosen.
