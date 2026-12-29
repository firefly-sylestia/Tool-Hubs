# Firefly Presence

Firefly Presence is a standalone Android app that detects Amazon Music playback and helps hand the
matching track to Spotify. It is a separate module and does not modify Chime, Network Switcher,
Data Warden, JUNE, or the shared design system.

## Current implementation

- Uses Android's NotificationListenerService access to subscribe to active media sessions.
- Reads Amazon Music's public MediaSession metadata: title, artist, album and duration.
- Shows whether the Amazon Music session is currently playing.
- Opens a Spotify web search for the detected title and artist for a user-confirmed hand-off.
- Keeps the last observed session snapshot locally in app-private preferences.

## Important Spotify limits

The search hand-off is not Spotify playback. It does not create Spotify Listening Activity or insert
tracks into Spotify's official listening history. Those only reflect playback Spotify itself records.
Spotify's documented playback-control features have Premium requirements for starting arbitrary
track URIs; OAuth does not remove that restriction. Firefly must verify real Spotify player state
before reporting a successful sync.

Samsung per-app audio routing and volume are user-configured through Samsung's own sound controls.
A normal third-party app cannot silently set another app's private per-app volume using public Android
APIs.

## Next milestones

1. Add Spotify OAuth Authorization Code with PKCE and account capability diagnostics.
2. Add Spotify catalogue search, exact-version matching and a confirmation screen for ambiguous
   versions.
3. Add supported Spotify playback hand-off and verify the active Spotify player state; never fake
   listening history.
4. Add Samsung audio-routing guidance and integration diagnostics.

## Permissions

Enable Notification access for Firefly Presence in Android Settings. Android requires this
user-granted access for active media-session observation. Firefly does not request microphone,
accessibility, root or Shizuku privileges.
