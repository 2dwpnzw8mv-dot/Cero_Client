# RUBY Client 2.2.3

- Deferred cosmetic render-layer creation until the first actual render, avoiding early renderer initialization during client startup.
- Made the badge HTTP client lazy so it is created only when badge polling is configured and needed.
- Preserved the branded loading overlay, OneClient UI, cosmetics, badges, HUD, emotes, swing controls, and FPS settings.

## Previous 2.2.2 changes
- Added animated player emotes: Wave, Cheer, Dance, and Heart.
- Fixed swing speed so the setting changes the actual vanilla hand-swing duration.
- Reconnected the RUBY badges toggle to player-name and tab-list badges.
- Added more FPS controls for view distance, simulation distance, entity render distance, biome blending, and VSync.
- Fixed the branded loading overlay by targeting Minecraft's actual SplashOverlay class.
