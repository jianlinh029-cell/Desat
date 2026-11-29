# Desat

<img src="docs/icon-512.png" width="96" align="right" alt="Desat icon">

**Selective desaturation for Minecraft Java Edition.** Mute the world, keep ores readable, and keep the HUD untouched — even with Iris shaders enabled.

[中文说明](README.zh-CN.md)

**Author:** Suiyun · **License:** MIT

![Desat 100% with Complementary shaders](docs/screenshots/06-complementary-100.png)

## Why another saturation mod?

Most existing saturation tools either take over the shader pipeline, desaturate the whole screen including the GUI, or use HSV-style color removal that crushes dark tones. Desat is a small client-side post-effect layer built around three rules:

- **Luma-preserving:** desaturate toward Rec.709 luminance instead of pulling channels apart.
- **Selective protection:** keep high-chroma pixels (ores, redstone, team colors) readable at 100% strength.
- **World only:** the HUD is rendered after the post-effect, so hotbar, chat, and health stay untouched.

## Features

- 0–100% global desaturation, 101 pre-generated strength levels.
- Rec.709 luma-preserving algorithm with a mild contrast curve and 1/255 dither to reduce banding.
- Chroma-based key-color protection (`threshold 0.28 / softness 0.12 / protect 0.85` by default).
- HUD isolation: only the world frame is processed.
- Iris + Sodium coexistence. Vanilla, Sodium-only, Iris without shaders, and Iris + Complementary were tested.
- Per-dimension multipliers: Overworld `1.0`, Nether `0.8`, End `0.7` by default.
- Four presets: Movie 35%, Overcast 55%, Horror 75%, PvP 20%.
- F6 toggle, F7 preset cycle, `/desat` client commands.
- Optional Mod Menu + Cloth Config screen.

## Compatibility

| Component | Version |
| --- | --- |
| Minecraft | 1.21.11 |
| Fabric Loader | 0.20.1+ |
| Fabric API | 0.141.6+1.21.11 (required) |
| Java (runtime) | 21+ |
| Mod Menu | 17.x (optional) |
| Cloth Config | 21.11.x (optional) |
| Iris | 1.10.8 tested; 1.9.x intended |
| Sodium | 0.8.15 tested; 0.7.x intended |

`environment: client` — do not install on a dedicated server.

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and `desat-0.1.0.jar` into `.minecraft/mods`.
3. Optional: install Mod Menu and Cloth Config to get the in-game config screen.
4. Launch the game. The mod works without Iris; install Iris/Sodium if you want shaders.

## Usage

| Input | Action |
| --- | --- |
| `F6` | Toggle Desat on/off |
| `F7` | Cycle presets: movie → overcast → horror → pvp |
| `/desat on` / `off` | Enable / disable |
| `/desat status` | Show base strength, dimension, effective strength, active effect |
| `/desat strength <0-100>` | Set exact strength |
| `/desat preset <movie\|overcast\|horror\|pvp>` | Apply a preset |

Config file: `config/desat.json`. The Mod Menu screen edits the same file.

## Build

Requirements:

- **JDK 25** to run Gradle/Loom 1.19.6 (the Java target is still 21).
- Network access to Mojang, Fabric, and Modrinth Maven on the first build.

```bash
./gradlew build
```

Output:

```
build/libs/desat-0.1.0.jar
build/libs/desat-0.1.0-sources.jar
```

The first build downloads Minecraft assets and libraries. On Linux headless machines, run the client with a virtual display; a normal desktop is fine for development.

## Screenshots

| Vanilla | Desat 60% | Desat 100% (ores protected) |
| --- | --- | --- |
| ![](docs/screenshots/01-vanilla.png) | ![](docs/screenshots/02-desat-60.png) | ![](docs/screenshots/03-desat-100.png) |

| Complementary, Desat off | Complementary + Desat 55% |
| --- | --- |
| ![](docs/screenshots/04-complementary-off.png) | ![](docs/screenshots/05-complementary-55.png) |

## How it works

Desat reuses Minecraft's vanilla `post_effect` pipeline instead of writing a custom `RenderPipeline`:

1. A `post_effect` JSON samples `minecraft:main`, runs `desat:post/desat`, writes to a swap target.
2. A second blit pass writes the swap target back to `minecraft:main`.
3. The strength is selected by switching between 101 generated `desat_0.json` … `desat_100.json` resources.
4. A Mixin `@Invoker` accessor calls the private `GameRenderer#setPostEffect`.

The shader computes Rec.709 luma, mixes toward gray by `strength`, protects pixels whose chroma exceeds a threshold, applies a mild contrast curve, and adds a sub-LSB dither.

## Known limitations

- Chroma protection is screen-space, not a block/entity mask. Dark ores such as coal and iron become grayer at 100%, by design.
- No hold-to-compare key yet; F6 is a toggle.
- Dimension multipliers are implemented and shown in the config screen; only the Overworld path was exercised in the recorded test run.
- Performance was measured only on llvmpipe software rendering at 854×480 (roughly 10–30 FPS). Real-GPU 1080p numbers are not available yet.
- No NeoForge port, no OptiFine support, no server-side sync.

## License

MIT. See [LICENSE](LICENSE).
