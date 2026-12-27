# CERO Client — Minecraft Java 1.21.11

A client-side Fabric HUD / quality-of-life mod with a monochrome animated ClickGUI.

## Included in this first build
- Right Shift opens the CERO menu.
- Black / charcoal interface with animated entrance.
- Overview, HUD, and Interface tabs.
- FPS, CPS, ping, coordinates, keystrokes, and armor HUD toggles.
- Compact HUD and animation settings.
- Settings saved to `config/cero-client.properties`.
- No automated gameplay inputs, combat automation, or anti-cheat evasion.

## Build requirements
- Java 21 JDK
- Gradle 8.14 or compatible Gradle installation
- Internet access for Gradle to download Minecraft, Fabric Loom, Loader, and Fabric API

## Build
From this folder, run:

### Windows
```bat
gradle build
```

### macOS / Linux
```sh
gradle build
```

The remapped mod JAR should be generated in:
`build/libs/cero-client-1.0.0.jar`

If the build produces both a normal and `-sources` JAR, install only the normal remapped JAR.

## Install
Put the generated JAR in the `mods` folder of a Minecraft 1.21.11 Fabric instance.
Fabric Loader and Fabric API are required.

## Platform notes
This is a standard Fabric Java mod, not a native launcher. Windows is the primary target.
Android launchers that support Fabric 1.21.11 may be able to load the same JAR, subject to their Java/runtime and rendering compatibility.
iOS Amethyst compatibility is not guaranteed: it depends on the exact Amethyst fork, its Fabric implementation, Java runtime, and available APIs. Test on a separate instance and keep a backup.
