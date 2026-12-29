## 2.1.0
- Bumped the RUBY Client release version to 2.1.0.
- Updated the Gradle project version so the built JAR and Fabric metadata use 2.1.0.

## 2.0.2
- Added server-relayed RUBY presence detection for players using the same client.
- Added a red RUBY diamond watermark beside confirmed users in the TAB list and above their in-world name tags.
- Added an optional server-side relay entrypoint; indicators appear only when the server has RUBY installed and relays presence.

## 1.3.17
- Fixed Free Look camera smoothing so interpolation runs on rendered frames instead of client ticks, removing visible stepped/jumping movement.

## 1.3.16
- Added an EXTRAS tab with persistent toggles for particles, fog, lava and water overlays, cave ambience, inventory HUD, and potion HUD.
- Added a viewmodel animation-speed control.
- Added inventory hotbar and active-effect HUD renderers.

# RUBY Client changelog

## 1.3.15
- Fixed the pause-menu disconnect action so it no longer shifts every vanilla pause button to the left.
- Kept the disconnect action centered at the bottom of the pause menu.
- Launcher dashboard now reports the current client release rather than the outdated 1.3.2 news entry.

## 1.3.14
- Replaced the standard menu click sound with Minecraft's amethyst block-break sound at a lower pitch.
- Hover feedback uses a slightly higher, still low-pitched amethyst break; button clicks use a deeper pitch.
- Click audio now fires only when a RUBY main-menu action is activated, not on empty menu space.
- Retained the existing optional rumble attempt; actual rumble depends on native/controller support and is not guaranteed.
