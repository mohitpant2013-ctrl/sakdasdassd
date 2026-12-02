# DeftCull (Forge 1.16.5, Java 8)

Client FPS mod, OptiFine-friendly. Entity/occlusion culling (Forge events), fast chunk fill,
particle / block-entity / item / frame distance culling (Mixin), one-time fast settings + OptiFine fast options.
Mixin parts need MixinBootstrap (or any mod that already provides Mixin); if absent the rest still works.

## Build on GitHub
1. Create a new repo, upload everything from this folder (including `.github` and `gradle`).
2. Open the **Actions** tab -> **build** -> wait for green.
3. Download the **deftcull-jar** artifact (zip) -> put the jar in `mods`.

## Build locally
Install JDK 8, run `BUILD.bat`. Jar: `build/libs/`.

## Config
`config/deftcull-client.toml`. F6 toggles culling in game.

## JVM args (Java 8, 6 GB RAM)
`-Xms1G -Xmx2560M -XX:+UseG1GC -XX:MaxGCPauseMillis=50 -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=30 -XX:G1ReservePercent=15 -XX:+DisableExplicitGC -XX:+AlwaysPreTouch`

## Experimental / off by default
- `renderScalePercent` (<100) and `skipSky` touch classes OptiFine also patches. They are off by default; Mixin skips them safely if they don't apply.
