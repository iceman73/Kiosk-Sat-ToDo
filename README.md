# Stocker Direct To-do

Native Kiosk Satellite checklists with Home Assistant WebSocket subscriptions. No helper sensors or credentials required. Configured for `todo.bjs_costco`, `todo.supermarket`, `todo.reminders`.

Run **Build direct to-do plugin** in GitHub Actions, extract the artifact and install the inner plugin ZIP. Keep the working calendar plugin enabled. Test completing and restoring items before production use. Local build: `python3 build.py` with JDK 17 and Android SDK.

This is experimental source; Android build and device behavior remain unverified. Add/manage opens Home Assistant; inline typing is not implemented.
