# Desat

<img src="docs/icon-512.png" width="96" align="right" alt="Desat 图标">

**Minecraft Java 版的低饱和调色模组。** 让世界变灰、让矿石仍然可辨，并保持 HUD 原样——开着 Iris 光影也能用。

[English](README.md)

**作者：** Suiyun · **许可：** MIT

![Desat 100% + Complementary 光影](docs/screenshots/06-complementary-100.png)

## 为什么再做一款饱和度模组？

常见的饱和度工具通常有三个问题：抢占整个光影管线；把包括 GUI 在内的整屏一起灰度化；用 HSV 直接抽色，导致暗部发灰。Desat 是一个很小的客户端后处理层，围绕三条原则设计：

- **亮度守恒：** 朝 Rec.709 亮度混合，而不是把 RGB 三个通道硬拉开。
- **选择性保护：** 高色度像素（矿石、红石、队伍色）在 100% 强度下仍然保留色相。
- **只作用于世界：** HUD 在后处理之后绘制，物品栏、聊天栏、生命值不受影响。

## 功能

- 0–100% 全局去饱和，预生成 101 档强度。
- Rec.709 亮度守恒算法，附加轻微 S 曲线与 1/255 抖动，减少色带。
- 基于色度的关键色保护（默认 `threshold 0.28 / softness 0.12 / protect 0.85`）。
- HUD 隔离：只处理世界画面。
- 与 Iris + Sodium 共存；已测试原版、仅 Sodium、Iris 无光影、Iris + Complementary 四种组合。
- 分维度倍率：默认主世界 `1.0`、下界 `0.8`、末地 `0.7`。
- 四套预设：电影 35%、阴天 55%、恐怖 75%、PvP 20%。
- F6 开关、F7 循环预设、`/desat` 客户端命令。
- 可选 Mod Menu + Cloth Config 配置界面。

## 兼容性

| 组件 | 版本 |
| --- | --- |
| Minecraft | 1.21.11 |
| Fabric Loader | 0.20.1+ |
| Fabric API | 0.141.6+1.21.11（必需） |
| Java（运行时） | 21+ |
| Mod Menu | 17.x（可选） |
| Cloth Config | 21.11.x（可选） |
| Iris | 实测 1.10.8；设计目标 1.9.x |
| Sodium | 实测 0.8.15；设计目标 0.7.x |

`environment: client`——不要装到专用服务端。

## 安装

1. 为 Minecraft 1.21.11 安装 Fabric Loader。
2. 把 [Fabric API](https://modrinth.com/mod/fabric-api) 和 `desat-0.1.0.jar` 放进 `.minecraft/mods`。
3. 可选：安装 Mod Menu 与 Cloth Config，获得游戏内配置界面。
4. 启动游戏。不装 Iris 也能用；需要光影时再装 Iris/Sodium。

## 使用

| 操作 | 作用 |
| --- | --- |
| `F6` | 开关 Desat |
| `F7` | 循环预设：movie → overcast → horror → pvp |
| `/desat on` / `off` | 启用 / 关闭 |
| `/desat status` | 显示基础强度、维度、实际强度、当前后处理 |
| `/desat strength <0-100>` | 设置精确强度 |
| `/desat preset <movie\|overcast\|horror\|pvp>` | 应用预设 |

配置文件：`config/desat.json`。Mod Menu 界面修改的是同一个文件。

## 构建

要求：

- **JDK 25** 运行 Gradle / Loom 1.19.6（编译目标仍是 Java 21）。
- 首次构建需要访问 Mojang、Fabric 与 Modrinth Maven。

```bash
./gradlew build
```

产物：

```
build/libs/desat-0.1.0.jar
build/libs/desat-0.1.0-sources.jar
```

首次构建会下载 Minecraft 资源与依赖。Linux 无头机器需要虚拟显示；普通桌面环境可直接开发。

## 截图

| 原版 | Desat 60% | Desat 100%（矿石保留） |
| --- | --- | --- |
| ![](docs/screenshots/01-vanilla.png) | ![](docs/screenshots/02-desat-60.png) | ![](docs/screenshots/03-desat-100.png) |

| Complementary，Desat 关闭 | Complementary + Desat 55% |
| --- | --- |
| ![](docs/screenshots/04-complementary-off.png) | ![](docs/screenshots/05-complementary-55.png) |

## 实现方式

Desat 复用原版 `post_effect` 后处理管线，而不是自写 `RenderPipeline`：

1. `post_effect` JSON 采样 `minecraft:main`，运行 `desat:post/desat`，写入 swap 目标。
2. 第二个 blit pass 把 swap 写回 `minecraft:main`。
3. 强度通过 101 份 `desat_0.json` … `desat_100.json` 资源切换。
4. 用 Mixin `@Invoker` 访问私有的 `GameRenderer#setPostEffect`。

着色器计算 Rec.709 亮度，按强度向灰色混合，对超过阈值的色度像素做保护，再叠加轻微对比曲线与低于 1 LSB 的抖动。

## 已知限制

- 关键色保护是屏幕空间色度判断，不是方块/实体掩码。煤、铁等暗色矿石在 100% 下会偏灰，这是设计取舍。
- 暂无“按住临时对比原图”按键；F6 是切换式。
- 分维度倍率已实现并可在配置界面调整，但录制测试只走了主世界路径。
- 性能只在 llvmpipe 软件渲染、854×480 下测过（约 10–30 FPS）；真实显卡 1080p 数据尚未测。
- 没有 NeoForge 移植、不支持 OptiFine、没有服务端同步。

## 许可

MIT，见 [LICENSE](LICENSE)。
