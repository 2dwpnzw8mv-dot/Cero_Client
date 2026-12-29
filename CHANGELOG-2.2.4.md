# RUBY Client 2.2.4

## Fixes
- Fixed the emote mixin targeting the wrong class for inherited player-model parts on Minecraft 1.21.11.
- Moved emote animation injection to `BipedEntityModel`, where the head, body, and arm fields are actually declared.
- Restricted the emote animation hook to player render states so other biped entities are unaffected.

## Retained features
- Branded loading overlay
- OneClient UI
- Cosmetics and badges
- Animated emotes
- Swing-speed control
- HUD and FPS settings

## Previous 2.2.3 fixes
- Deferred cosmetic render-layer creation until the first actual render.
- Made the badge HTTP client lazy to avoid eager startup initialization.
