# Spider Slime

Turns every spider into a **pink slime** that looks, squishes and sounds like a vanilla slime, with optional floating hearts.
Client-side only: spiders behave exactly as before, and servers need nothing installed.

## Install

1. Pick the jar for your game from the [latest release](../../releases/latest).
2. Install the loader and the dependency listed for it below.
3. Drop the jar in your `mods` folder.

| Minecraft | Loader | Also install |
|---|---|---|
| 1.12.2 | Forge | nothing |
| 1.20.1 | Forge | nothing |
| 1.21.1 | NeoForge | nothing |
| 1.21.1, 1.21.8, 1.21.10, 1.21.11, 26.1.2 | Fabric | [Fabric API](https://modrinth.com/mod/fabric-api) (same MC version) |

Don't see your version? See [AGENTS.md](AGENTS.md) to add it.

## Config

`config/spidermod.json` appears after the first launch (same file and options on every version):

| Option | Default | What it does |
|---|---|---|
| `showHeartParticles` | `true` | Hearts around the slime |
| `heartIntervalTicks` / `heartsPerBurst` | `40` / `1` | How often / how many |
| `landingEffects` | `true` | Slime puffs and squish sound on landing |
| `extraSpiders` | modded spider ids | More mobs to turn into slimes, e.g. `"mymod:cave_crawler"` |
| `autoDetectSpiders` | `true` | Also converts any modded mob that extends the vanilla spider class |

Restart the game after editing. Modded spiders that don't extend the vanilla spider class must be listed in `extraSpiders`.

## Build it yourself

```bash
cd platforms/fabric-1.21.11
./gradlew build      # jar in build/libs/
```

Needs the JDK for that target (8 for 1.12.2, 21 for 1.20.1, NeoForge and Fabric 1.21.x, 25 for 26.1.2).
All targets: `scripts/build-all.sh`. Rebranding: edit the root `gradle.properties`.

Licensed CC BY-NC-SA 4.0, see [LICENSE](LICENSE).
