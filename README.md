# VexView 2.7.3 · Minecraft 1.8.9 / 1.12.2 双版本客户端

[![Minecraft](https://img.shields.io/badge/Minecraft-1.8.9%20%2F%201.12.2-green.svg)](#兼容性)
[![Forge](https://img.shields.io/badge/Forge-2318%20%2F%202859-orange.svg)](#兼容性)
[![Build](https://img.shields.io/badge/build-Gradle%208.14%20%2F%20JDK%2017-brightgreen.svg)](#构建)
[![Verified](https://img.shields.io/badge/in--game%20verified-0%20crash-success.svg)](#验证)

**`build/libs/vexview-2.7.3.jar` 同时支持 Forge 1.8.9 和 1.12.2**, 启动时自动选择版本。两个版本的 Java 源码、语言文件和贴图都在本仓库内。
服务端继续使用官方 **VexView 2.7.3 Spigot 插件**，通信协议、配置文件、贴图目录、本地化 key 全部保持原样，
1.8.9 客户端可以直接连现有的 VexView 服务器。

> 本项目只是**移植**：模组逻辑、协议、美术资源都来自原作者。版权与致谢见 [致谢与版权](#致谢与版权)。

---

## 目录

- [为什么需要 1.8.9 版](#为什么需要-189-版)
- [功能](#功能)
- [安装](#安装)
- [兼容性](#兼容性)
- [截图](#截图)
- [构建](#构建)
- [验证](#验证)
- [已知差异与限制](#已知差异与限制)
- [目录结构](#目录结构)
- [常见问题](#常见问题)
- [致谢与版权](#致谢与版权)

---

## 为什么需要 1.8.9 版

1.8.9 仍是 PvP / 小游戏服务器最常用的版本之一，而官方 VexView 只维护到 1.12.2。
1.8.9 与 1.12.2 之间隔着 1.9 的战斗改动、1.11 的物品栈重构、1.12 的文本组件与 Forge 事件大改，
模组的 GUI / HUD / 计分板 / 聊天系统几乎全部要改，没法直接跑。

本移植逐项把这些差异对齐，并在**真实 1.8.9 客户端**里跑通了从「服务端数据包」到「屏幕上画出来」的完整链路。

## 功能

与原版 2.7.3 一致，服务端插件发的每一类数据包都已移植：

| 模块 | 说明 |
| --- | --- |
| 自定义 GUI | `gui` 包：背景贴图、文本、图片、GIF、MC 图片、Base64 图片、按钮、勾选框、输入框、多行文本域、滚动列表、物品槽、玩家/实体绘制 |
| HUD | 元素级增删改查（`hud` 包），支持相对布局与「超级 HUD」 |
| TAG / WorldTag | 世界内漂浮文字、图片、GIF 标签（`tag` / `worldtag` 包） |
| 计分板 | 完全自定义侧边栏（`scorebroad` 包），支持动态替换与关闭 |
| GameMenu | 替换原版 ESC 菜单，右侧带服务器公告/更新日志面板（`gamemenu` 包） |
| 公告 | 右上角滚动公告，`NORMAL / WARN / DOWNLOAD` 三种图标（`announce` 包） |
| 自定义药水 | 服务器下发的图标 + 名称 + 计时，显示在背包效果栏（`potion` 包） |
| 特效 | 闪电等屏幕特效（`effects` 包） |
| 聊天 | 频道化聊天界面、频道切换、聊天输入框美化（`ChatVexView` 频道） |
| 背包 / 物品预览 | 自定义背包 GUI、物品 Hover 预览、旋转物品展示、ToolTip 背景图 |
| 验证与自动连接 | 进服验证界面、断线重连、自动连接（`ver` 包） |
| 引导 | 首次进服的 VexView 引导教程（`guide` 包） |
| 动态更新 | 运行中热更新 HUD / 元素（`dynamic` 包） |
| 图片管线 | HTTP / 本地文件 / Base64 / GIF 四种来源，带缓存与失败提示 |

需要说明的是：`extra`（服务器下发物品动作）等全部数据包分派都在 `NetPacketManager` 里，未做删减。

### AerVexHorn 滚动公告

两版客户端都支持新版 AerVexHorn 的同一行连续喊话. 每条消息只发送一次, 客户端使用 Minecraft 自己的字体宽度, 后一条与前一条相隔至少 10 个 GUI 像素. 同一行只画一次背景, 第一条进入时淡入, 最后一条离开后淡出. 在服务端的 `plugins/AerVexHorn/config.yml` 中用 `flowview.height` 调整顶部位置百分比, `flowview.background-height` 调整背景条高度, `flowview.background-transparency` 调整透明度. 原版外观分别为 `15`、`14`、`0.525`.

只有带 `aervexhorn:1` 附加字段的公告才会接续. 普通 `sendFlowView` 在相同高度会替换当前内容, 不同高度仍可并存. 旧客户端只读取原有正文和背景开关, 同行仍会覆盖.

## 安装

**客户端**

1. 安装 Minecraft **1.8.9** 或 **1.12.2** 对应的 Forge。
2. 从 `mods` 及其版本子目录移出旧版 VexView, 只放本项目构建的 `build/libs/vexview-2.7.3.jar`。原版 1.12.2 文件可能同名, 请留意来源。开启版本隔离时, 两个实例各放同一份 JAR。不要解压重打包, Windows 会合并仅大小写不同的语言文件。
3. 启动游戏，模组会自己生成 `config/vexview.cfg`（与原版同结构，可直接沿用 1.12.2 的配置）。

**服务端**

不需要装任何东西，继续用官方 **VexView 2.7.3 Spigot 插件**即可。
本地贴图放在客户端 `vexview/textures/`（可在 `config/vexview.cfg` 的 `imagepath.local_path` 里改），
插件端下发的 `[local]xxx.png` 会自动从该目录读取。

## 兼容性

| 项目 | 版本 |
| --- | --- |
| Minecraft | 双版本 JAR 仅接受 1.8.9 和 1.12.2，不含中间版本 |
| Forge | 实测 1.8.9-11.15.1.2318、1.12.2-14.23.5.2859 |
| 服务端插件 | VexView 2.7.3（Spigot，协议不变） |
| 客户端模组 | 仅客户端；服务端与其它玩家不需要安装 |
| Java | 8 |

双版本包未测试 OptiFine 组合及实际 Spigot 服务器。1.8.9 移植版额外的[图片限制](docs/IMAGE-RESOURCE-LIMITS.md)等修复不会自动应用到 1.12.2 原版。

## 截图

**加载**（`5 mods loaded`，模组被 FML 正常识别）

![主菜单](docs/evidence/main-menu-5mods.png)

**服务端下发的自定义 GUI**（背景贴图 + 文本元素 + 按钮元素，由服务器 `gui` 包驱动）

![自定义 GUI](docs/evidence/in-game-custom-gui.png)

**GameMenu**：按钮走本地化文案，右侧是服务器公告/更新日志面板

![GameMenu](docs/evidence/game-menu-fixed.png)

## 构建

安装 **JDK 17**, 在仓库根目录运行 Gradle Wrapper。构建产物兼容 Java 8。Gradle Wrapper 会准备构建工具和依赖, 无需预装游戏或提供原版 VexView JAR。

```sh
# Linux / macOS
./gradlew clean build
```

```bat
:: Windows
.\gradlew.bat clean build
```

只发布根目录的 **`build/libs/vexview-{version}.jar`**。版本号在 `gradle.properties` 中设置, 也可用 `-Pversion=2.7.4` 覆盖。两个子项目的 `build/libs/` 只存放中间产物。

`forge189` 与 `forge1122` 使用 Unimined 分别编译对应的 Forge 源码并重映射成 SRG。根项目的 `jar` 任务合入两版实现、共享 `org.json` 和资源, 包内保留 `en_US` / `zh_CN` 与 `en_us` / `zh_cn` 两套语言路径。公共入口 `UniversalMod` 只初始化当前游戏版本的实现。

首次构建需要联网解析 Gradle、Unimined、Minecraft、Forge、MCP 等通用依赖。构建不访问其他 VexView 仓库, 不使用外部 VexView 映射表、预编译模组或 Git 子模块。缓存齐全后可用 `./gradlew --offline clean build`。

`build` 自动执行 `test` 和 `verifyMod`, 检查文件名、模组元数据、唯一入口、两版关键类、Java 8 字节码与资源。[GitHub Actions](.github/workflows/build.yml) 在 Ubuntu 使用相同命令构建并上传根项目 JAR。

## 验证

在仓库根目录运行 `./gradlew test` (Windows 使用 `.\gradlew.bat test`) 即可单独执行回归测试。测试不会启动游戏, HTTP 下载测试只访问本机回环地址。

| 任务 | 检查内容 |
| --- | --- |
| `:test` | 两版共用的 FlowView 排版、间距、换行与附加字段 |
| `:forge189:test` | 实体预览、HUD 层级、Base64 分包、连接与纹理缓存、图片下载与超时、队列、解码限制、本地路径 |
| `:verifyMod` | 发布包文件名、元数据、唯一入口、两版关键类、Java 8 字节码和资源 |

根项目和 1.8.9 子项目的测试报告分别位于 `build/reports/tests/test/index.html` 和 `forge189/build/reports/tests/test/index.html`。

实机验收时, 在两个独立的 Forge 实例中分别安装同一个发布包, 检查模组识别、配置生成、界面翻译、公告和本地图片。历史单版本测试结果见 [1.8.9 移植验证报告](docs/VERIFICATION-1.8.9.md)。

## 已知差异与限制

移植的目标是“效果一致”，但 1.8.9 确实缺一部分 API，以下差异都是**等价替换或不可实现**，不是偷懒：

| 项 | 情况 |
| --- | --- |
| 1.9+ 新增实体 | `Evoker / Vindicator / Illusioner / Vex / Shulker / Parrot / PolarBear / Llama / EvokerFangs / AreaEffectCloud` 等 1.8.9 不存在，图鉴里不渲染；`Husk→Zombie`、`Stray/WitherSkeleton→Skeleton`、`ElderGuardian→Guardian`、`DragonFireball→LargeFireball`、各种马→`Horse` 做近似替代 |
| 自定义药水 | 1.8.9 注册表在 preInit 后冻结、且没有 `Potion(boolean,int)`，改为 preInit 预注册 32 良性 + 32 负面槽位，运行期只换图标/名字。同屏最多 64 种不同名自定义药水 |
| 药水 HUD 图标 | 1.8.9 没有 `Potion#renderHUDEffect`（原版只在背包里画效果），背包内效果条目照常显示自定义图标与计时 |
| 物品 ToolTip | 1.8.9 没有 `RenderTooltipEvent`，改为在各 GUI 的 `renderToolTip` 覆写里调用等价逻辑 |
| 平滑帧插值 | `Minecraft#getRenderPartialTicks()` 在 1.8.9 是私有字段，通过 Forge 的 `ObfuscationReflectionHelper` 读取，数值一致 |
| Boss 血条隐藏 | 1.8.9 只有 `BOSSHEALTH` 一个元素类型（无 `BOSSINFO`），功能保留 |
| 声音 | 1.8.9 没有 `SoundEvent/SoundEvents`，改用 `PositionedSoundRecord` + 同名声音资源 |

## 目录结构

```
src/main/java/            1.8.9 移植源码及两版共享的 org.json
forge189/build.gradle     1.8.9 编译、重映射与测试配置
forge189/src/test/java/   1.8.9 回归测试及测试用的简化游戏对象
forge1122/src/main/java/  1.12.2 源码（lk.vexview.mc1122.*）
forge1122/build.gradle    1.12.2 编译与重映射配置
src/universal/java/       双版本公共 Forge 入口
src/shared/java/          两版共用的 FlowView 排版
src/test/java/            FlowView 排版与字段回归
src/main/resources/       共享资源及元数据模板
build.gradle              根项目发布包及自动检查
gradle/wrapper/           Gradle Wrapper 及版本校验配置
docs/PORTING_GUIDE.md     1.12.2 与 1.8.9 API 对照
docs/VERIFICATION-1.8.9.md  逐项验证报告
docs/evidence/            实机截图
```

## 常见问题

**Q：按钮/提示显示成 `goto.server.website` 这种 key？**
用本仓库构建的 jar（语言文件已按 1.8.9 规则改名）。自己改源码时记得 `assets/vexview/lang/` 必须是 `en_US.lang` / `zh_CN.lang`。

**Q：一打开带物品槽的 GUI 就崩？**
那是 `ItemStack.EMPTY` 语义问题，本仓库已修复（见 [1.8.9 验证报告](docs/VERIFICATION-1.8.9.md)）。

**Q：服务端要不要装这个 mod？**
不要。服务端只装官方 VexView 2.7.3 Spigot 插件；这个 jar 是纯客户端模组。

**Q：能不能用在 1.12.2？**
可以, 使用根项目产物 `build/libs/vexview-2.7.3.jar`。旧的 `*-1.8.9.jar` 仍只支持 1.8.9。

**Q：其他 VexView 仓库不可用时还能构建吗？**
可以。其他仓库链接仅用于注明来源, 直接克隆本项目即可维护两个客户端。

## 致谢与版权

* 原始模组 **VexView 2.7.3** © **LK520**、**lona**、**PluginsCDTribe** — <https://www.vexview.top/>
  模组逻辑、通信协议、贴图资源全部归原作者所有。
* 1.12.2 反混淆源码来源：[ysxiaoyu/VexView-Full-deobf](https://github.com/ysxiaoyu/VexView-Full-deobf/tree/c0a8071a533549a961fda1e8183ac5617ebc130b)。本仓库已保留源码, 并调整包名和入口。
* 反混淆与反编译工具：CFR 0.152、Vineflower、ASM。

本项目包含客户端源码、移植改动、Gradle 构建配置和回归测试，不包含 Minecraft 本体文件，不主张对原始代码的任何权利。
如果你是在维护已经使用 VexView 的服务器，本项目只是让这些服务器能在 1.8.9 上继续使用。
**若原作者对公开本项目有异议，联系后立即下架。**

本仓库自行编写的文档可自由参考与复用。

---

<details>
<summary>English summary</summary>

One client-side **VexView 2.7.3** JAR for Forge **1.8.9** and **1.12.2**. Both source trees are included.
The server keeps using the official VexView 2.7.3 Spigot plugin: packet formats, config layout, texture
folders and translation keys are unchanged, so a 1.8.9 client can join an existing VexView server.

* Build with JDK 17: `./gradlew clean build` → `build/libs/vexview-2.7.3.jar` (Java 8 bytecode).
* Verified in a real 1.8.9 client: FML loads the mod, and the full
  `packet → gzip → channel event → JSON dispatch → render` chain is exercised for
  `gui` / `hud` / `tag` / `scoreboard` / `gamemenu` / `announce` / `potion` / `effects`.
* Run `./gradlew test` for the shared and 1.8.9 regression tests. `./gradlew build` also verifies the combined JAR.
* Known 1.8.9 gaps (1.9+ entities, `Potion#renderHUDEffect`, `RenderTooltipEvent`, …) are documented
  in [已知差异与限制](#已知差异与限制) with their equivalents.

Not affiliated with the original authors. All mod logic © LK520 / lona / PluginsCDTribe.
Will be taken down on request from the authors.
</details>
