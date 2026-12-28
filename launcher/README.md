# RUBY Launcher

RUBY Launcher desktop companion for Minecraft Java Edition. This branch adds a live Minecraft version catalogue and a required launcher-update gate.

## Implemented in this branch
- Windows Electron desktop shell and local JAR mod management.
- Fetches Mojang's official version manifest and lists the full catalogue returned by Mojang, including releases, snapshots, old beta/alpha entries and other published version types.
- Checks GitHub Releases for launcher updates at startup in packaged builds.
- When a newer launcher release is detected, displays a blocking required-update screen; the user can continue after the update is downloaded and installed.
- Keeps launcher updates separate from Minecraft version catalogue updates.
- Corrected the GitHub update feed to `SolarionDevs/Ruby-Client`.
- Bumped launcher package version to 0.3.5.

## Important current limitations
The version catalogue is discovery only in this commit. It does **not** yet install every Minecraft version, resolve/download Java runtimes, install loaders, authenticate Microsoft accounts, or launch game instances. Those are required before claiming full end-to-end support for every Minecraft version. Runtime and mod-loader compatibility must be checked per selected version.

The required-update gate is activated when the configured GitHub release feed reports a newer release. A network/update-check failure is currently reported in Settings rather than treated as proof that an update exists.

## Requirements and build
- Windows 10/11
- Node.js 20+
- `npm install`
- `npm start` for development
- `npm run dist` to build the Windows installer
