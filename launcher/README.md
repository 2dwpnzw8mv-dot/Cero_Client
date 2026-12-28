# RUBY Launcher

RUBY Launcher desktop companion for Minecraft Java Edition. This branch adds a live Minecraft version catalogue, managed Java runtime downloads and a required launcher-update gate.

## Implemented in this branch
- Windows Electron desktop shell and local JAR mod management.
- Fetches Mojang's official version manifest and lists the published version catalogue.
- Checks GitHub Releases for launcher updates at startup in packaged builds; a detected update locks the launcher until installation and restart.
- When a newer launcher release is detected, downloads it and displays a blocking required-update screen until installation and restart.
- Installs Eclipse Temurin JRE packages for Windows x64: Java 8, 16, 17, 21 and 25.
- Stores managed runtimes under the launcher's user-data directory and detects already-installed runtimes.
- Correct GitHub update feed: `SolarionDevs/Ruby-Client`.
- Launcher package version: 0.3.9.

## Runtime compatibility notes
Common Minecraft Java runtime requirements include Java 8 for many older releases, Java 16 for Minecraft 1.17, Java 17 for 1.18 through 1.20.4, and Java 21 for 1.20.5 and newer. The correct runtime must ultimately be selected from the actual Minecraft version metadata, not just a broad version guess. Java 25 is listed as an available runtime, but is not automatically assigned to a Minecraft version by this branch.

## Current limitations
- This build still does not install Minecraft/Fabric game files or launch the game. Secure Microsoft authentication must be configured before online-mode launching can be enabled.
- Automatic runtime downloads currently support Windows x64 only. macOS, Linux, Windows ARM and mobile runtime management are not implemented here.
- Creates RUBY-managed instance folders and automatically installs the latest published RUBY Client JAR into each new Fabric instance.
- Runtime installation uses Eclipse Adoptium's Temurin JRE distribution. Availability depends on the upstream API and network access.
- A network/update-check failure is reported in Settings; it is not treated as proof that an update exists.

## Requirements and build
- Windows 10/11 x64
- Node.js 20+
- `npm install`
- `npm start` for development
- `npm run dist` to build the Windows installer
