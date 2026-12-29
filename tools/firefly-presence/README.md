# Firefly Presence

Firefly Presence detects Amazon Music playback and bridges to Spotify on the same Android device.

## Spotify integration modes

### Spotify Web search — no developer setup

This mode is available immediately, including on Spotify Free:

- Firefly reads the current Amazon Music title and artist.
- It opens Spotify's public web search for that track.
- You choose the correct version and continue in Spotify.

It does not require a Spotify Developer account, Client ID, OAuth, Premium, or a Client Secret. It is a manual hand-off, not background playback or an automatic Spotify history insertion.

### Spotify App Remote — installed Spotify app

This mode uses Spotify's official Android App Remote SDK to communicate with the Spotify app running as a background service. It can read player state and issue supported playback commands without displaying Spotify's player UI.

It requires:
- Spotify installed and signed in on the phone.
- A Spotify Developer app and its Client ID.
- The package name and signing fingerprint registered in the Developer Dashboard.
- One-time user authorization for the `app-remote-control` scope.

#### Set it up

1. Open [Spotify Developer Dashboard](https://developer.spotify.com/dashboard) and sign in with your Spotify account.
2. Create an app. Give it a name and description.
3. Add this redirect URI exactly:

   ```
   com.sylestia.toolhubs.fireflypresence://callback
   ```

   The value must match character-for-character: no spaces, no trailing slash, and keep the lowercase scheme/host exactly as shown. Firefly now includes a **Copy redirect URI** action so you can paste the same value into the dashboard. If Spotify reports `redirect_uri: Not matching configuration`, open your app Settings in the Developer Dashboard, replace any mistyped value with the URI above, and save.

4. Add the Android package name:

   ```
   com.sylestia.toolhubs.fireflypresence
   ```

5. Get the signing SHA-1 fingerprint for the build you install. In Android Studio, open the Gradle tool window and run **Tasks → android → signingReport** (or run `./gradlew :tools:firefly-presence:signingReport`). Register the SHA-1 fingerprint in the Spotify app settings if the dashboard asks for it. Debug and release signing fingerprints are different.
6. Copy the **Client ID** from the Spotify app settings. Do not copy or embed the Client Secret.
7. In the repository root, create or edit your local `gradle.properties` file (do not commit this file) and add:

   ```properties
   spotifyClientId=PASTE_CLIENT_ID_HERE
   ```

8. Sync Gradle, build and install Firefly Presence. Open it and tap **Connect installed Spotify** once to approve remote control.

The app reads the Client ID from the Gradle property at build time. A build made without that property still has the credential-free Spotify Web search mode; App Remote stays unavailable until configured.

## Does it require Spotify Premium?

- **Spotify Web search:** No.
- **App Remote connection and player-state reading:** the SDK itself connects to the installed Spotify app after user authorization; account playback entitlements still apply to the actions Spotify permits.
- **Starting a specific track on demand:** may be restricted on Spotify Free. Firefly must check the account capability and verify the actual player state rather than claiming success.
- **Spotify Web API playback control / Web Playback SDK:** Spotify documents Premium requirements for playback streaming/control endpoints and the Web Playback SDK.

A Client ID is not a Premium subscription and OAuth does not bypass account restrictions. Spotify's current developer dashboard and API eligibility rules may also limit Web API access for Free developer accounts.

## Background operation

Amazon Music detection uses Android's notification-listener/media-session access. Spotify remains responsible for its own playback service. The intended remote flow is short-lived: connect, send a supported command, verify player state, then disconnect. Firefly does not need to keep its UI open to receive Amazon media-session updates, though Samsung battery optimisation settings can affect background reliability.

## Permissions

Enable Notification access for Firefly Presence in Android Settings. No microphone, accessibility, root or Shizuku permission is required.

## Important limitations

Spotify's own Listening Activity and listening history only reflect playback that Spotify actually performed. Firefly cannot insert tracks into Spotify's official history. Spotify Web search is a manual hand-off and is not counted as an automatic sync.
