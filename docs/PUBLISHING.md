# Publishing checklist

This file is for the maintainer. It is not required to build or use the mod.

## 1. Build the release jar

```bash
./gradlew clean build
```

Upload `build/libs/desat-0.1.0.jar` (not the `-sources` or `-dev` jar) to GitHub Releases and Modrinth.

## 2. GitHub repository

Suggested repository name: `Desat` or `desat`.

1. Create a public repository under the `Suiyun` account.
2. Push this source tree. `.gitignore` already excludes `build/`, `run/`, `.gradle/`, and local `libs/`.
3. Confirm the **Build** workflow passes in Actions.
4. Create tag `v0.1.0` and a release titled `Desat 0.1.0`.
5. Attach `desat-0.1.0.jar`. The source archive can be left to GitHub's auto-generated source zip.
6. Add the Modrinth project link to the repository description once it exists.

## 3. Modrinth project

| Field | Value |
| --- | --- |
| Project name | Desat |
| Slug | `desat` |
| Summary | Selective desaturation for Minecraft. Mutes the world, keeps ores readable, works with Iris. |
| Project type | Mod |
| License | MIT |
| Environment | Client-side only |
| Loaders | Fabric |
| Game versions | 1.21.11 |
| Required dependency | Fabric API |
| Optional dependency | Mod Menu, Cloth Config |

Tags to consider: `Utility`, `Tweaks`, `Graphics` (choose the closest available Modrinth categories).

### Required dependency note

Fabric API is required at runtime. Mod Menu and Cloth Config are optional; without them the mod still works via F6/F7 and `/desat`, but there is no settings screen.

## 4. Listing description (EN)

```
Desat is a small client-side desaturation layer for Minecraft 1.21.11 Fabric.

It mutes the world without turning the HUD gray, and it protects high-chroma pixels so ores, redstone, and team colors stay readable even at 100% strength. The shader desaturates toward Rec.709 luminance instead of using HSV channel removal, which keeps dark tones from collapsing.

- 0–100% strength, 101 pre-generated levels
- Chroma-based key-color protection
- HUD stays untouched
- Works with Iris and Sodium; tested with Complementary Reimagined
- Per-dimension multipliers and four presets
- Optional Mod Menu + Cloth Config screen
- F6 toggle, F7 preset cycle, /desat commands

Requires Fabric API. Client-side only.
```

## 5. Listing description (中文)

```
Desat 是一个 Minecraft 1.21.11 Fabric 的客户端低饱和调色模组。

它让世界降饱和，但不会把 HUD 一起变灰；基于色度的关键色保护让矿石、红石、队伍色在 100% 强度下仍然可辨。着色器朝 Rec.709 亮度混合，而不是用 HSV 直接抽色，避免暗部发灰。

- 0–100% 强度，101 档预生成
- 基于色度的关键色保护
- HUD 不受影响
- 与 Iris、Sodium 共存；已用 Complementary Reimagined 实测
- 分维度倍率与四套预设
- 可选 Mod Menu + Cloth Config 界面
- F6 开关、F7 循环预设、/desat 命令

需要 Fabric API。仅客户端。
```

## 6. Gallery order

1. `docs/screenshots/01-vanilla.png` — vanilla baseline
2. `docs/screenshots/02-desat-60.png` — 60% world desaturation
3. `docs/screenshots/03-desat-100.png` — 100%, ores protected
4. `docs/screenshots/04-complementary-off.png` — shader baseline
5. `docs/screenshots/05-complementary-55.png` — shader + Desat
6. `docs/screenshots/06-complementary-100.png` — shader + 100%

## 7. Pre-release checks

- [ ] `./gradlew build` passes with JDK 25.
- [ ] `desat-0.1.0.jar` loads on a clean 1.21.11 Fabric client with only Fabric API.
- [ ] F6, F7, and `/desat status` work in a single-player world.
- [ ] Mod Menu screen opens when Mod Menu + Cloth Config are installed.
- [ ] Iris + shader pack still renders, and Desat still changes the world.
- [ ] No `run/`, `build/`, `.gradle/`, or third-party jars are committed.
