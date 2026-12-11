# NIVEA VISUAL (Minecraft Java 1.21.11 • Fabric + JavaFX Launcher)

Full multi-module project with `:common`, `:launcher`, and `:client`:
- Launcher (`:launcher`): JavaFX dark obsidian + ice-cyan UI, Microsoft OAuth2 device-code flow, Mojang 1.21.11 installer, Fabric Meta profile resolver, process launcher with live log streaming, update checker.
- Shared (`:common`): `ClientProfile`, `AccountSession`, `OSUtils`.
- Client (`:client`): `ModuleManager`, typed settings (`Boolean`, `Number`, `Mode`, `Color`), `Render2D` & `Render3D`, `PlayerESPModule`, `WorldVisualsModule`, `EntityVisualsModule`, `PlayerModelModule`, `CosmeticFeatureRenderer`, `HudManager` + `HudEditorScreen` (with grid snapping), `StatsHudElement`, `KeystrokesHudElement`, `CrosshairHudElement`, `TargetHudElement`, `AnimationsModule`, `OptimizationModule`, `ConfigManager` (`PVP` / `LEGIT` / `VISUALS` + backups), `NiveaClickGuiScreen` (with sliders, color presets, and 3D entity preview), `NiveaTitleScreen`, and Fabric mixins.

## Build
```bash
./gradlew :client:remapJar :launcher:build
```
*(On Windows, use `gradlew.bat`.)*
