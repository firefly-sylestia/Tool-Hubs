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
