# RUBY Mobile

Native mobile app foundations for Android and iOS, kept separate from the Electron desktop launcher.

## Current scope (0.1.0)
- Native RUBY-branded navigation and dark UI.
- Home, Minecraft versions, touch-control preferences, and settings screens.
- Android debug APK build and iOS Simulator app build through GitHub Actions.

## Important limitations
These are app foundations, not yet playable Minecraft launchers. Minecraft game downloads, instance creation, Microsoft authentication, mod-loader installation, Java runtime integration, and actual game launching are not implemented. Touch-control settings currently demonstrate the mobile UI and are not yet injected into a running game. Renderer options are informational placeholders until device capability detection exists.

Android CI produces a debug APK that can be tested on Android devices. iOS CI produces an unsigned Simulator app archive, not an installable iPhone IPA. Installing on a physical iPhone requires an Apple-signed build with the appropriate provisioning profile; this repository does not contain signing credentials.

Mobile capes are intentionally excluded.
