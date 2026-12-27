# CERO Client 1.2.0 — Minecraft Java 1.21.11

A client-side Fabric HUD / quality-of-life mod with a monochrome animated ClickGUI and custom CERO title screen.

## Included
- Right Shift opens the CERO menu.
- Black / charcoal interface with animated entrance.
- Overview, HUD, and Interface tabs.
- FPS, CPS, ping, coordinates, keystrokes, and armor HUD toggles.
- Custom CERO main menu with Singleplayer, Multiplayer, Options, and Quit.
- Compact HUD, accent themes, and decorated title-screen sky palettes.
- Optional minimal-particle performance mode that can restore the previous particle setting when disabled.
- Settings saved to `config/cero-client.properties`.
- No automated gameplay inputs, combat automation, or anti-cheat evasion.

## Build requirements
- Java 21 JDK
- Gradle 8.14 or compatible Gradle installation
- Internet access for Gradle to download Minecraft, Fabric Loom, Loader, and Fabric API

## Build
From this folder, run `gradle build`.

The remapped mod JAR is generated in `build/libs/cero-client-1.2.0.jar`.

## Install
Put the generated JAR in the `mods` folder of a Minecraft 1.21.11 Fabric instance. Fabric Loader and Fabric API are required.

## Platform notes
This is a standard Fabric Java mod, not a native launcher. Android launchers that support Fabric 1.21.11 may be able to load the same JAR, subject to their Java/runtime and rendering compatibility. iOS Amethyst compatibility is not guaranteed and depends on the exact fork and runtime.
