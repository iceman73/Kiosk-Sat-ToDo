# Stocker Direct To-do v1.1

Add **To-do List (Direct)** to a native Kiosk Satellite dashboard and select a Home Assistant `todo` entity in the card settings. Configure title, icon, accent, item count and completed visibility independently per card. Existing card types remain compatible, with their original list defaults. No helper sensors or credentials are needed.

The plugin discovers lists using a filtered HA render_template subscription, then subscribes directly to up to seven alphabetically ordered lists. Cards show up to ten pending and five completed items; use Home Assistant for larger lists and adding items. No hardcoded server URL. Fixed card sizing remains the default; adjust rows in the editor as needed.

Build via GitHub Actions or `python3 build.py`. Install the inner ZIP in Plugin Manager. Runtime testing required.
