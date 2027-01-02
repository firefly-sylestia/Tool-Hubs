# Widget Maker

Widget Maker is a standalone Android app for building home-screen widgets from reusable blocks.

## Foundation — 0.2.0

- Native Jetpack Compose block editor with a live in-app preview.
- Import widget bundles from ZIP files through Android's document picker.
- Reads a cascade hierarchy from `cascade.json`, `widget.json` or `structure.json`.
- Supports nested `container` and `list` blocks and preserves their child hierarchy.
- Validates archive entry paths and bounds JSON size and block count; ZIP entries are never extracted to shared storage.
- Save-and-refresh for existing Widget Maker home-screen widgets.
- Native Android **Add to Home** flow through `requestPinAppWidget` (Android 8.0+).

## ZIP format

A bundle is a standard ZIP containing one JSON structure file at its root or inside one folder. The importer looks for `cascade.json`, `widget.json` or `structure.json`.

Minimal example:

```json
{
  "version": 1,
  "name": "My widget",
  "blocks": [
    { "type": "text", "text": "Good morning" },
    {
      "type": "container",
      "children": [
        { "type": "text", "text": "Nested title" },
        { "type": "button", "label": "Open app" }
      ]
    },
    { "type": "spacer" }
  ]
}
```

Supported block types: `text`, `image`, `button`, `progress`, `ring`, `list`, `spacer`, and `container`. Text can be supplied as `text`, `content` or `label`; nested blocks use `children` (or `blocks`). The current runtime renders text, button-style labels, progress labels, spacers, lists and containers. Image blocks are preserved in the imported structure but image asset rendering is not implemented yet.

## Platform boundaries

- Android only shows the native pin confirmation UI; the launcher decides final placement and may require the user to drag the widget onto the home screen.
- The import flow does not execute scripts or commands embedded in an archive.
- ZIP import is local-only and does not upload the selected file.

## Development

Module: `:tools:widget-maker` · package: `com.sylestia.toolhubs.widgetmaker` · minimum Android API 26.
CI is the build authority for this repository.
