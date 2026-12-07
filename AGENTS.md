# AGENTS.md: guide for AI assistants and beginners

Spider Slime is a client-side mod that renders spiders as a pink vanilla-style slime. One repo, one folder per target.

## Layout
- `gradle.properties` (root): mod id, name, version, authors, license. Edit here to rebrand.
- `common/`: plain Java 8, **no Minecraft imports**. Config, squish maths, heart timing. Has tests. All behaviour that must match across versions goes here.
- `common/assets/`: shared texture, icon, `minecraft/sounds.json`. Copied into every jar automatically.
- `platforms/<loader>-<mc>/`: thin adapter per target (renderer, overlay layer, client entrypoint, build files).
- `gradle/common.gradle`: wires `common/` + assets + metadata templates into each platform.

## I just want the mod
Download the jar for your Minecraft + loader from the GitHub **Releases** page; install Fabric API for Fabric builds. If your version isn't there, add it (below).

## Add a new Minecraft version (same loader)
1. `cp -r platforms/fabric-1.21.11 platforms/fabric-1.22` (copy the closest version, including `gradlew` and `gradle/`).
2. Edit its `gradle.properties` (`minecraft_version`, `minecraft_range`, `yarn_mappings`, `loader_version`, `loom_version`, `fabric_version`, `java_version`). Find values at fabricmc.net/develop (Fabric) or files.minecraftforge.net (Forge).
3. Change the project name in `settings.gradle`.
4. `JAVA_HOME=<jdk> ./gradlew build`. Fix compile errors: Minecraft renames/moves rendering classes between versions; only `src/main/java/spidermod/client/*` should need edits. Compare with the nearest working platform.
5. Register it in `.github/workflows/build.yml`, `.github/workflows/release.yml`, `scripts/build-all.sh` and the README table.

## Add a new loader (e.g. NeoForge)
Copy the closest platform of the same Minecraft era (`neoforge-1.21.1` is the worked example: it is `forge-1.20.1` with the NeoForge package names and event classes). Replace the build plugin, the metadata template (`fabric.mod.json` / `mods.toml` / `mcmod.info`; use `${mod_id}`-style placeholders, filled via `configureMetadata(...)`), and the entrypoint. Keep calling the same `common/` classes. No mixins are used or needed: renderers are registered through the loader's renderer-registry API and particles are spawned from a client tick. Only add a mixin if no public API exists, and then declare it in the loader's mixin JSON.

## Parity rule (important)
Every platform must behave identically. Never put logic only in one platform:
- Squish, scale, shadow: `SlimeScale`, `SquishState`/`SquishTracker`.
- Hearts and landing effects: `HeartParticles`, `SlimeEffects`.
- Config: `SpiderSlimeConfig` (single JSON file `config/<mod_id>.json`).
- Sounds/textures: `common/assets/`.
Platform code only calls these. After any change, confirm each platform still builds.

## Add a config option
1. Add a public field with a default in `common/.../SpiderSlimeConfig.java` (clamp/validate in `load`).
2. Use it from the shared logic in `common/` if possible, otherwise read `config.<field>` in each platform's `SpiderSlimeClient`.
3. Add a row to the README config table and a unit test if it has logic.
Gson reads/writes it, and existing user files keep working (missing keys get defaults).

## Make another mob a slime
Add its id (`modid:name`) to `extraSpiders` in the config. Subclasses of the vanilla spider are found automatically (`autoDetectSpiders`): 1.12.2 swaps renderers by class at startup; newer versions check each entity as it enters the client world (before it can be drawn, so no original-model frame), swap the renderer in the game's renderer map via `common/.../RendererMap.java` (found by generic type, so it works with any mappings). If a future Minecraft changes that map, detection quietly turns off and `extraSpiders` still works.

## Build / test
- `cd common && ./gradlew test`
- `cd platforms/<x> && JAVA_HOME=<jdk> ./gradlew build` (jar in `build/libs/`; `./gradlew runClient` to play-test)
- JDKs: 8 for forge-1.12.2, 21 for forge-1.20.1, neoforge-1.21.1 and fabric-1.21.x, 25 for fabric-26.1.2. Never commit JDK paths; use `JAVA_HOME` or `~/.gradle/gradle.properties`.

## Releasing
Bump `mod_version` in the root `gradle.properties`, commit, then `git tag v1.0.1 && git push --tags`. The `release` workflow builds every target and attaches the jars with notes (`.github/release-notes.md`).
