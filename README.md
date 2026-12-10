# Stocker Direct To-do

Native Home Assistant to-do list cards for Kiosk Satellite. Uses authenticated WebSocket subscriptions without helper sensors. Supports Costco, Supermarket and Reminders. Build using the GitHub Actions workflow, then install the resulting plugin ZIP through Plugin Manager. Device testing is required before production use.

Entities: `todo.bjs_costco`, `todo.supermarket`, `todo.reminders`. No credentials are stored. Add/manage opens Home Assistant; inline typing is not implemented.
