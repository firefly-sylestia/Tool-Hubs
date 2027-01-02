# Tool Hubs delivery checklist

## Firefly Presence — Spotify remote-control foundation

- [x] Integrate Spotify's official Android App Remote SDK.
- [x] Add one-time authorization UI and local Client ID configuration.
- [x] Check on-demand playback capability before exact-track playback.
- [x] Verify Spotify player state after a track command.
- [x] Use short-lived remote connections and let Spotify own background audio playback.
- [ ] Add Spotify Web API search with OAuth PKCE and exact-version matching.
- [ ] Persist Amazon Music to Spotify URI matches and trigger playback from the background listener.
- [ ] Validate the complete flow on Samsung One UI with Free and Premium accounts.

## Fancy 0.1.0 — clean clipboard history

- [x] Register a standalone `:tools:fancy` module and add it to the Android CI matrix.
- [x] Capture text, links and photos from the clipboard on open/resume and while Fancy is in front, plus a share target and an invisible Quick Settings tile capture activity.
- [x] History and Pinned tabs, search, All/Links/Photos filters, five-line text clamping, link chips, photo thumbnails and a full detail sheet.
- [x] Copy, Share, Add to note and Pin on every clip; swipe left to delete and swipe right to pin/unpin with haptic indicators.
- [x] Clean iOS-style intro, Settings with auto-capture switch, capture status checker, storage cleanup and version display.
- [ ] Verify clipboard capture, Quick Settings tile, share target and photo copy/share on a physical Android 13+ device.

## Contacts 0.2.0 — clean iOS-style restyle, backup, intro and settings

- [x] Replace the glass palette and hard rims with solid surfaces, soft elevation, filled fields, capsule buttons and solid colour accents.
- [x] Add swipe actions (left to Graveyard, right to favourite) with haptic arming, indicators and spring-back, plus press-scale feedback and icon morphs.
- [x] Add JSON export/import backup for contacts and the Graveyard through the system file picker.
- [x] Add a permission gate, live permission checker in Settings, three-page intro with replay, and version display.
- [ ] Verify the restyled screens, gestures, backup and permission checker on a physical Android device.

## Contacts 0.1.0 — One UI-style contacts with a Graveyard

- [x] Register a standalone `:tools:contacts` module and add it to the Android CI matrix.
- [x] Read, add, edit, star and delete the phone's real contacts through ContactsContract.
- [x] Search, A–Z sections, Favourites tab, and hold-to-copy on contact rows and phone/email lines.
- [x] Call, Message, Email, WhatsApp, Share and Copy actions, plus a glass action sheet.
- [x] Graveyard tab that keeps deleted contacts with every field and action, restore, permanent delete and empty-with-confirmation.
- [ ] Verify the full read/write/graveyard flow and runtime permissions on a physical Android device.

## Desktop launcher — MC Launcher 0.16.0, one copy of the game, and a launch that says why it died


## Widget Maker 0.1.0 — editor and widget foundation

- [x] Register a separate Android app module without changing existing tools.
- [x] Add the first block model, Compose editor, preview and local JSON persistence.
- [x] Render the saved block document through a Jetpack Glance home-screen widget.
- [x] Add app documentation and release APK CI coverage.
- [ ] Persist independent documents and settings per widget ID.
- [ ] Add responsive 2×2, 4×2 and 4×4 layouts, reconfiguration and template pinning.
- [ ] Add media-session discovery and multi-player controls for Spotify, Amazon Music, Samsung Music and local players.
- [ ] Add device, calendar, weather, Health Connect and web-feed blocks.
- [ ] Add action chains, priority conditions and optional Shizuku controls.
- [ ] Verify widget updates, media controls and reboot recovery on a physical Android device.
