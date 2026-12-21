# Discord Bot Client (Android)

A native Android (Kotlin + Jetpack Compose) client that lets you log in with a **Discord Bot Token** inside a Discord-inspired dark mobile interface.

## Features

- **Bot Token Login & Encrypted Storage**
  - Authenticate directly with Discord API v10 & Gateway WebSocket (`wss://gateway.discord.gg/?v=10&encoding=json`)
  - Automatic `"Bot "` prefix handling, show/hide toggle, and paste button
  - Saves bot tokens locally using Android Keystore (`EncryptedSharedPreferences`)
  - Multi-bot quick switcher right from the login screen and settings sheet
- **Discord-Style Interface, Loading Screen & Icon**
  - Custom Blurple adaptive launcher icon (+ monochrome themed icon & legacy mipmaps)
  - Android 12+ native splash screen flowing into an animated loading screen with live status updates and `DID YOU KNOW` tips
  - Mobile drawer layout with **Server Rail** (`#1E1F22`), **Collapsible Channel List** (`#2B2D31`), **Chat View** (`#313338`), and **Member List** sheet
  - Role-colored usernames, `APP` / verified bot badges, date dividers, grouped messages, reply preview lines, reactions, pins, and animated GIF avatars
  - Markdown rendering (bold, italic, underline, strikethrough, inline code, code blocks, spoilers, mentions, links)
  - Rich **Embed** rendering and a built-in **Embed Builder** (`+` button in the composer)
  - Live **typing indicator**, unread indicators, Gateway ping (`ms`), and auto-reconnect
  - Automatic fallback when privileged intents (`Message Content`, `Server Members`) are disabled in the Discord Developer Portal
  - **Direct Messages** tab (open a DM by User ID or tap any member)
  - **Bot Presence Editor**: switch between Online / Idle / Do Not Disturb / Invisible and set Playing / Watching / Listening / Competing activities live

## Building the APK on GitHub

This repository includes a GitHub Actions workflow at [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) that automatically compiles and tests the Android APK on every push/PR to `master` / `main` (and via manual **Run workflow**).

1. Open the **Actions** tab on GitHub.
2. Select the latest **Build Android APK** workflow run.
3. Under **Artifacts**, download either:
   - `DiscordBotClient-release-apk` (R8-minified, installable)
   - `DiscordBotClient-debug-apk` (debug-signed, installable)

### Optional: Custom Release Signing

To sign release builds with your own persistent keystore (so future updates install cleanly over older versions), add these repository **Secrets**:

- `KEYSTORE_BASE64` — base64-encoded `.jks` / `.keystore` file
- `KEYSTORE_PASSWORD` — keystore password
- `KEY_ALIAS` — key alias
- `KEY_PASSWORD` — key password

If omitted, `app-release.apk` falls back to debug signing so it remains directly installable.

## Discord Developer Portal Setup

1. Go to `https://discord.com/developers/applications` and select your bot application.
2. Under **Bot**, copy or reset your **Token**.
3. For full live message text and server member lists, enable:
   - **Message Content Intent**
   - **Server Members Intent**

## Local Build

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.