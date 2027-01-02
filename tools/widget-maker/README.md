# Widget Maker

Widget Maker is a standalone Android app for building home-screen widgets from reusable blocks.

## Foundation — 0.1.0

- Native Jetpack Compose block editor with a live in-app preview.
- Initial block model for text, image, button, progress, ring, list, spacer and container.
- Local JSON persistence for the current design.
- A real Android home-screen widget rendered with Jetpack Glance.
- Save-and-refresh flow for the installed widget.
- No account, network access or Shizuku requirement in the foundation.

The editor and widget renderer share the same persisted block model. The first pass keeps rendering conservative: block types that need richer remote-surface behaviour remain placeholders until their dedicated renderers land.

## Roadmap

1. **Editor and widget runtime:** per-widget-ID documents, responsive 2×2 / 4×2 / 4×4 layouts, reconfiguration, templates and pin-to-home flow.
2. **Visual system:** palette, typography, shapes, backgrounds, bitmap-backed glass effects, custom fonts and preview parity.
3. **Music engine:** active MediaSession discovery via NotificationListenerService; independent controller per session; player selection; supported transport/custom actions; progress, seeking, queue and album-art ambience.
4. **Live data:** device status, calendar, tasks, weather via Open-Meteo, Health Connect and user-configured HTTPS JSON/RSS feeds.
5. **Actions and automation:** app/deep-link/shortcut actions, safe action chains and priority-ordered conditions.
6. **Shizuku extras:** confirmed power/app controls and user-authored shell actions, all disabled gracefully when Shizuku is unavailable.

## Platform boundaries

- Home-screen widgets do not support arbitrary swipe gestures or drag-to-seek. Use explicit tap targets and supported Glance interactions.
- Notification-listener access is sensitive. Read only the media-session metadata and controls needed for the music feature; keep data on-device.
- Background refresh must respect Android scheduling limits and use event-driven updates where possible.
- Shizuku is optional. Core editing, widgets and ordinary data blocks must work without it.
- Imported custom commands must never execute without review and explicit approval.

## Development

Module: `:tools:widget-maker` · package: `com.sylestia.toolhubs.widgetmaker` · minimum Android API 26.

CI is the only build authority for this repository; see the root `AGENTS.md`.
