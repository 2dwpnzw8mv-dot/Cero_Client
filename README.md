# RUBY Client

A Fabric client-side mod for Minecraft **1.21.11**.

RUBY Client is developed by **SolarionDevs**. This repository contains the mod source code and GitHub Actions workflows used to build and publish project artifacts.

## Project information

| Item | Value |
| --- | --- |
| Project | RUBY Client |
| Minecraft | 1.21.11 |
| Mod loader | Fabric |
| Java | 21 |
| Current project version | 2.2.5 |

## Requirements

- Minecraft Java Edition **1.21.11**
- Fabric Loader for Minecraft 1.21.11
- Fabric API for Minecraft 1.21.11
- Java 21

## Download

Get published builds from the repository's **Releases** page:

**[Download RUBY Client releases](https://github.com/SolarionDevs/Ruby-Client/releases)**

If a build is available only as a GitHub Actions artifact, open the successful workflow run and download the `RUBY-Client-JAR` artifact.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API version.
3. Download the RUBY Client JAR from Releases.
4. Place the JAR in your Minecraft `mods` folder.
5. Launch Minecraft using your Fabric profile.

## Building from source

The project uses Gradle, Fabric Loom, and Java 21. Automated builds are available under **Actions → Build RUBY Client**. Successful runs upload a `RUBY-Client-JAR` artifact.

## Versioning

The mod version is defined by `mod_version` in `gradle.properties`. Keep it in sync with release names and generated JAR filenames.

## Issues and contributions

When reporting a bug, include the Minecraft version, Fabric Loader version, steps to reproduce, and a log or crash report when available.

---
<p align="center"><strong>RUBY Client</strong><br>Built for Minecraft Java Edition.</p>
