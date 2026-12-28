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
| Current project version | 1.3.1 |

## Requirements

To run a built release, make sure you have:

- Minecraft Java Edition **1.21.11**
- Fabric Loader for Minecraft 1.21.11
- Fabric API for Minecraft 1.21.11
- Java 21 (required by the development/build environment)

## Download

Get published builds from the repository's **Releases** page:

**[Download RUBY Client releases](https://github.com/SolarionDevs/Ruby-Client/releases)**

If a build is available only as a GitHub Actions artifact, open the successful workflow run and download the `RUBY-Client-JAR` artifact from its **Artifacts** section.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API version.
3. Download the RUBY Client JAR from Releases.
4. Place the JAR in your Minecraft `mods` folder.
5. Launch Minecraft using your Fabric profile.

Do not put the JAR in the resource-pack or shader-pack folders.

## Building from source

The project uses Gradle, Fabric Loom, and Java 21.

The automated build is available under **Actions → Build RUBY Client**:

1. Open the [GitHub Actions page](https://github.com/SolarionDevs/Ruby-Client/actions).
2. Select **Build RUBY Client**.
3. Choose **Run workflow** (or push a commit to `main` to trigger the workflow).
4. When the run succeeds, download the `RUBY-Client-JAR` artifact from the run page.

Build output is generated under `build/libs/`.

## Versioning

The mod version is defined by `mod_version` in `gradle.properties`. Keep it in sync with release names and generated JAR filenames when preparing a new release.

## Issues and contributions

Found a bug or have an idea? [Open an issue](https://github.com/SolarionDevs/Ruby-Client/issues) with the Minecraft version, Fabric Loader version, steps to reproduce, and a log or crash report when available.

---

<p align="center">
  <strong>RUBY Client</strong><br>
  Built for Minecraft Java Edition.
</p>
