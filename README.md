# Direct To-do for Kiosk Satellite

[![Build direct to-do plugin](https://github.com/iceman73/Kiosk-Sat-ToDo/actions/workflows/build.yml/badge.svg)](https://github.com/iceman73/Kiosk-Sat-ToDo/actions/workflows/build.yml)

A native Kiosk Satellite dashboard plugin for Home Assistant to-do lists, maintained by [iceman73](https://github.com/iceman73). It uses live Home Assistant WebSocket subscriptions through Kiosk Satellite's existing authenticated connection. No helper sensors, custom Home Assistant YAML, hardcoded server address or additional credentials are required.

## Features

- Select a Home Assistant `todo` entity directly in each dashboard card.
- Customize title, icon, accent color, visible item count and completed-item visibility.
- Mark items complete and restore completed items using their unique IDs.
- Show optional due dates and due times when provided by Home Assistant.
- Tap the card header or Open / undo to open a scrollable details popup; tap individual items to complete or restore them.
- Synchronize changes from Home Assistant through live subscriptions.

## Requirements

- Kiosk Satellite 2026.12.10 or later.
- Android API 24 or later, with Kiosk Satellite connected to Home Assistant.
- At least one Home Assistant to-do entity.

## Installation

1. Open [GitHub Actions](https://github.com/iceman73/Kiosk-Sat-ToDo/actions/workflows/build.yml) and select a successful build.
2. Download the `installable-direct-todo` artifact (GitHub sign-in may be required).
3. Extract the artifact and upload the inner `direct-todo-1.3.0.zip` in Kiosk Satellite Plugin Manager's Developer Tools.
4. Enable **Direct To-do**.
5. Edit a native dashboard, add **To-do List (Direct)** and select the desired entity. Repeat for any other list.

## Card settings

| Setting | Description |
| --- | --- |
| To-do list | Native entity picker filtered to the todo domain |
| Display name | Optional custom title; defaults to the entity name |
| Icon | MDI icon picker |
| Accent color | Custom color |
| Maximum visible items | 2–10 |
| Show completed items | Optional completed-item rows |
| Show remaining count | Toggle pending-item count |
| Show due dates | Show dates or date/time when provided by the integration |

## Current limitations

The plugin discovers up to seven alphabetically ordered to-do entities automatically using a Home Assistant template subscription, then subscribes directly to their items. The card shows up to ten pending and five completed items. Use Home Assistant or Assist to add items or manage larger lists. Resize fixed-height cards as needed. Successful compilation does not establish device compatibility; live synchronization and touch interactions require runtime testing.

## Updating from v1.2

Install v1.3 over v1.2; the plugin ID and card key are unchanged. The details popup scrolls when its contents exceed the screen height. The existing data limits remain in place.

## Migration from earlier versions

Version 1.2 changes the plugin ID to `direct-todo` and removes household-specific card presets. Install it as a new plugin and replace old dashboard cards with the generic **To-do List (Direct)** card, choosing the desired entity again. Disable or uninstall the previous plugin only after migration. Home Assistant to-do data is not migrated or modified by installation.

## Development

Builds run automatically on pushes to main and pull requests targeting main. Manual dispatch is also available. For a local build, install Python, Git, JDK 17 and Android SDK platform/build tools, then run:

```sh
python3 build.py
```

The build script uses the official [Kiosk Satellite plugin SDK](https://github.com/jxlarrea/kiosk-satellite-plugins) and writes the ZIP to `dist/`.

## License

MIT — see [LICENSE](LICENSE). Maintainer: [iceman73](https://github.com/iceman73).
