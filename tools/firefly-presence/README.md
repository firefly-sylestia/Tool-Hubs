# Firefly Presence

Firefly Presence detects Amazon Music playback and can remotely control the Spotify app installed on the same device. It is isolated from the other Tool-Hubs apps.

## Current implementation

- Android notification-listener access observes Amazon Music media sessions and track metadata.
- Spotify's official Android App Remote SDK is integrated.
- A one-time authorization flow connects Firefly to the installed Spotify app.
- The remote controller includes an exact-track command that checks the account's on-demand capability and verifies Spotify's player state.
- The existing Spotify search hand-off remains available.

## Background model

Amazon media-session detection continues while Firefly's UI is not open. The Spotify bridge is designed for short-lived connections: connect when a confirmed Spotify URI is ready, send the command, verify the player state, then disconnect. Spotify itself owns audio playback and continues in its own background service. Firefly does not keep a permanent App Remote connection alive.

## Setup

1. Create an app in the Spotify Developer Dashboard.
2. Register redirect URI: com.sylestia.toolhubs.fireflypresence://callback
3. Add this to your local Gradle gradle.properties (do not commit credentials): spotifyClientId=YOUR_SPOTIFY_CLIENT_ID
4. Install Spotify, sign in, open Firefly and authorize remote control once.

## Spotify Free

Spotify requires the canPlayOnDemand capability for an individual track URI. Firefly checks this before sending the command. A Free account may not be allowed to start an exact track on demand; the app must not silently substitute a shuffled playlist. Spotify listening history only reflects actual Spotify playback.

## Remaining work

- Spotify Web API search with OAuth PKCE and exact-version matching.
- Store confirmed Amazon-to-Spotify URI matches and trigger the remote command from the background listener.
- Samsung audio-routing guidance and real-device validation on One UI.
