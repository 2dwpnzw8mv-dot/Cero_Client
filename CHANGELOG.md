## 2.0.1\n- Fixed the initial RUBY splash overlay so Minecraft's original loading lifecycle can finish; the custom animation no longer cancels vanilla splash rendering.\n- Corrected the retro font resource path to use a valid lowercase Minecraft identifier.\n\n## 1.3.18
- Replaced the initial Minecraft resource-loading splash with a dedicated RUBY Client loading screen and animated progress indicator.
- Added drag-to-position editing for stats, coordinates, keystrokes, armor, inventory, potion effects, and voice-status HUD widgets; positions persist between sessions.
- Reworked the pause-screen presentation with a clear RUBY-branded header and framed layout while retaining Minecraft's built-in pause actions.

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
