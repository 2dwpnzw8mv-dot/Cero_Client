# RUBY Launcher

A Windows desktop companion for RUBY Client, built with Electron.

## Current MVP
- Dark crimson RUBY interface.
- Reads the selected Minecraft game directory.
- Lists local JAR mods.
- Adds JAR files to the mods folder.
- Enables/disables mods by renaming `.jar` to `.jar.disabled` (no deletion).
- Opens the game folder, project repository, release page and official Minecraft download page.
- Saves the selected game directory in the app's user-data folder.

## Requirements
- Windows 10/11
- Node.js 20 or newer

## Run from source
```powershell
cd launcher
npm install
npm start
```

## Build a Windows installer
```powershell
npm run dist
```
The installer is written to `launcher/dist`.

## Current limitations
This is the first launcher MVP. It does not yet authenticate Microsoft accounts, install Minecraft versions, download Fabric loaders, or launch a game instance itself. Use the official Minecraft Launcher for sign-in and game installation. Only add mods from sources you trust and make sure they match your Minecraft/Fabric version.
