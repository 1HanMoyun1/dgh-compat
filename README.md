# DGH Compatibility Bridge (DGH 模组兼容桥)

[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen.svg)](https://minecraft.net/)
[![NeoForge 21.1.244](https://img.shields.io/badge/NeoForge-21.1.244-orange.svg)](https://neoforged.net/)
[![Java 21](https://img.shields.io/badge/Java-21-blue.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-LGPL--3.0-blue.svg)](https://www.gnu.org/licenses/lgpl-3.0.html)

[English](#english) | [中文说明](#中文说明) | [2.4.62 release notes · 更新说明](https://github.com/1HanMoyun1/dgh-compat/releases/tag/v2.4.62) | [Changelog archive · 历史日志](changelogs/)

---

## English

### Introduction
**DGH Compatibility Bridge** (`dgh_cybernetics_compat`) is a Minecraft NeoForge (1.21.1) integration mod designed to seamlessly bridge **DGH (Don't Get Hurt)** medical mechanics with multiple popular gameplay, physics, and interaction mods.

It provides synchronized body part damage, limb amputation/transplantation, stretcher transportation, stasis/corpse management, physics ragdolls, and automated medical record keeping.

---

### Features & Multi-Language Support

#### 🌐 Language Support
- **Full Localization**: Complete **English (`en_us`)** and **Simplified Chinese (`zh_cn`)** translation for all UI, Keybindings, System Messages, Diagnostics, Scanner Reports, and Config Options.
- **Dedicated Server Friendly**: UI components and chat notifications automatically adapt to each player's client language using Minecraft's `Component.translatable` framework. Bedside medical record books (written item stacks) use uniform text generation to prevent multi-player encoding conflicts.

---

### Key Features & Integrations

#### 1. 🏥 Bedside surgery
- **Patient organ slots** show the selected patient’s DGH organs.
- **Diegesis** uses the same overhead view for self-care and other patients. Right-click the operating bed or its living patient. Examine a body part empty-handed or right-click with a medical item to treat it. Press **H** for the full DGH screen. Operating beds no longer allow vanilla sleep.
- **Cinematic Interactions** retains its own camera. With both installed, choose under **DGH → Priority → Operating bed**. Cinematic is the default. With just one installed, the bridge selects it automatically.

#### 2. 🚑 Emergency Medical Equipment & Scanners
- **Bedside CPR & Ventilation**: Interactive slots for Emergency Resuscitation Bags and Automatic CPR units with real-time audio and status sync.
- **Scanners & Diagnostics**: 
  - **Health Scanner**: Switchable detailed vs. rough symptom checkup.
  - **Blood Scanner**: Detailed blood status reports (% blood volume, infection/poisoning).
- **Bedside Medical Chart**: Automatically records treatment procedures, medical items used, and symptom logs into a writable Book and Quill.

#### 3. 🛌 Stretcher Transportation & Stasis Bag System
- **Stretcher Operations**: Securely transfer downed or unconscious patients onto stretchers and operating beds.
- **Stasis Bag**: Encapsulate downed players for safe long-distance transport. Wrapped corpses can undergo bed surgery directly; living players can be unwrapped safely on surgical beds.

#### 4. 🪓 Corpse & Inventory Integration (Player Corpses)
- **Corpse Relic Inspection**: Default key `F` allows players to inspect corpse items and DGH health snapshots.
- **Unified Corpse Data**: Integrates with *Player Corpses* natively without generating duplicate physical entities. Retains DGH health condition snapshots upon player death and respawn.
- **Carry On Compatibility**: Shift + Right-click empty-handed to pick up and carry downed patients or corpse bags.

#### 5. 🦴 Physics & Ragdolls (Ragdollified / Zarith)
- **Living Ragdolls**: Physics ragdoll body sync for downed entities while retaining real DGH health data.
- **Dynamic Hitbox Matching**: Localized damage detection calculated against rotated ragdoll limb hitboxes.
- **Point Blank Gunfire Integration**: Optional localized penetrating gunshot wounds and arm injury impact on gun handling/reloading.

---

### Mod Compatibility List

| Mod | Compatibility Description |
|---|---|
| **[DGH (Don't Get Hurt / 无伤大雅)](https://www.curseforge.com/minecraft/mc-mods/dont-get-hurt)** | Core medical system, body part vitality, wound & bleeding mechanics. |
| **[Player Corpses](https://www.curseforge.com/minecraft/mc-mods/player-corpses)** | Native corpse storage, DGH health snapshot persistence, relic inspection (`F`). |
| **[Carry On](https://www.curseforge.com/minecraft/mc-mods/carry-on)** | Hand-carrying downed players and wrapped corpse bags. |
| **[Ragdollified](https://www.curseforge.com/minecraft/mc-mods/ragdollified) & Zarith** | Physics ragdoll sync for downed players and localized limb hitboxes. |
| **[Point Blank (Vic's Point Blank)](https://www.curseforge.com/minecraft/mc-mods/vics-point-blank)** | Penetrating gunshot wounds & arm damage affecting firearm usage. |
| **[Diegesis](https://www.curseforge.com/minecraft/mc-mods/diegesis)** | Six body cards, equipment slots and automatic inventory scanning. Beta.37 needs NeoForge 21.1.253+. |
| **[Cinematic Interactions](https://www.curseforge.com/minecraft/mc-mods/cinematic-interactions)** | Immersive camera & interaction angles during medical operations. |

---

### Installation & Configuration

1. Place `dgh-compat-2.4.62.jar` into your Minecraft `mods` folder.
2. Install **DGH 1.3.4.2** and **NeoForge 21.1.244+** for Minecraft 1.21.1. DGH handles cyberware surgery and the optional Cloth Config screen.
3. Optional companion mods (**Player Corpses**, **Carry On**, **Ragdollified**, **Point Blank**) will be auto-detected and bridged if present.
4. With Cloth Config installed, open DGH settings in the mod list. Without Cloth, set `priority.operatingBed` in `config/dgh-compat-client.toml` to `CINEMATIC` or `DIEGESIS`.
5. In Diegesis, carry a health scanner for detailed findings or a blood analyzer for an independent blood report. Left-click the first three slots to place equipment or a book and quill. Right-click with an empty cursor to retrieve them.

---

### Building from Source

#### Requirements
- **JDK 21**
- Included Gradle wrapper and the local dependencies listed in [README.txt](README.txt)

#### Build Command
```bash
# Windows
build-local.cmd

# Linux / macOS
./gradlew clean assemble sourceBundle verifyBridge
./gradlew -PbridgeServerTests runBridgeServer
```
Output artifacts will be generated in `build/libs/` and `build/distributions/`.

---

### License
This project is released under the **GNU Lesser General Public License v3.0 (LGPL-3.0)**, the same license as the original DGH mod.

DGH Compatibility Bridge is a derivative work that links against DGH; therefore the compatibility bridge follows LGPL-3.0 to remain license-compatible with the upstream project.

See the [LICENSE](LICENSE) file for the full text, or read it online at <https://www.gnu.org/licenses/lgpl-3.0.html>.

---

## 中文说明

### 简介
**DGH 模组兼容桥** (`dgh_cybernetics_compat`) 是一款针对 Minecraft NeoForge (1.21.1) 开发的综合医疗与机制兼容模组。

本模组旨在将 **DGH（医生，综合医院）** 核心的生理损伤、部位生命值、伤口自愈及治疗体系，与物理布娃娃、玩家尸体、担架运输及枪械失能等多种玩法模组无缝连接。

---

### 语言与国际化支持

#### 🌐 双语完全支持
- **完整本地化**：模组内所有 **GUI 界面、快捷键、系统提示、设备诊断、扫描仪报告、手术说明** 均已提供完整的 **简体中文 (`zh_cn`)** 与 **英文 (`en_us`)** 双语翻译。
- **服务端/客户端感知**：客户端提示信息使用 `Component.translatable` 动态加载语言包，无论在单人还是多人在线服务器中，均能根据各玩家客户端的语言设置自动呈现对应文本。床头病历本文本采用统一格式化生成，避免多人在线时的编码兼容问题。

---

### 核心功能与兼容特性

#### 1. 🏥 床边手术
- **患者器官槽**显示当前患者所选部位的 DGH 器官。
- **Diegesis** 下右键手术床或床上活体患者，进入统一俯视场景。空手右键部位检查，手持医疗用品右键治疗，按 **H** 进入完整健康面板。手术床禁用原版睡眠。
- **电影化交互** 保留原有镜头。双装时从 **DGH → 优先级 → 手术床界面** 选择，默认使用电影化交互。只装一个时自动选择已安装的界面。

#### 2. 🚑 急救设备与医疗病历
- **床头急救设备**：手术床可挂载急救呼吸气囊与自动心肺复苏器，具备实时的音效与生理状态同步。
- **双扫描仪支持**：
  - **健康扫描仪**：背包持有时可切换查看患者的精准生理数据或粗略症状。
  - **血液扫描仪**：实时生成患者的血容比、失血量及血液毒素/感染报告。
- **病历本记录**：空手/持有书与笔可挂载床头病历，自动追踪追加治疗步骤与药物使用记录。

#### 3. 🛌 担架运输与停滞袋系统
- **担架转移**：支持将倒地伤员、濒死患者平稳转移至担架或手术床上。
- **停滞袋包裹**：倒地伤员可使用停滞袋打包运输。封袋尸体可在床上直接进行手术；活体伤员可安全放置于手术床上解包。

#### 4. 🪓 尸体与遗物管理 (Player Corpses)
- **按键查看遗物**：默认按 `F` 键（可在按键绑定中修改）直接查看遗物及死亡时刻的 DGH 健康快照。
- **原生尸体数据融合**：与 *Player Corpses* 原生尸体深度对接，保存并跟随死亡快照，不额外生成冗余实体。
- **Carry On 搬运**：空手潜行右键可使用 Carry On 抱起未封袋的倒地伤员或封袋尸体。

#### 5. 🦴 物理布娃娃与受击判定 (Ragdollified / Zarith)
- **活体布娃娃同步**：倒地伤员启用物理身体，保留真实 DGH 生理数据与受击包围盒。
- **旋转肢体判定**：DGH 伤害判定优先匹配服务端实时计算的物理旋转肢体箱。
- **Point Blank 枪械失能**：手臂受伤/截肢将直接影响 Point Blank 枪械的持枪稳定性与换弹速度；支持按弹着点生成部位贯穿伤。

---

### 模组兼容列表

| 模组名称 | 兼容与联动说明 |
|---|---|
| **[DGH（无伤大雅 / Don't Get Hurt）](https://www.curseforge.com/minecraft/mc-mods/dont-get-hurt)** | 提供核心生理健康、器官/肢体损伤、出血自愈等基础医疗逻辑。 |
| **[Player Corpses](https://www.curseforge.com/minecraft/mc-mods/player-corpses)** | 原生尸体容器对接、DGH 健康快照持久化、`F` 键遗物查看。 |
| **[Carry On](https://www.curseforge.com/minecraft/mc-mods/carry-on)** | 支持双手抱起倒地玩家及已封袋的尸体。 |
| **[Ragdollified](https://www.curseforge.com/minecraft/mc-mods/ragdollified) & Zarith** | 倒地实体物理布娃娃同步、物理旋转肢体精准受击箱。 |
| **[Point Blank（Vic's Point Blank）](https://www.curseforge.com/minecraft/mc-mods/vics-point-blank)** | 贯穿伤弹着点判定、手臂失能影响持枪与换弹。 |
| **[Cinematic Interactions](https://www.curseforge.com/minecraft/mc-mods/cinematic-interactions)** | 诊疗及手术过程中的电影化沉浸视角。 |
| **[Diegesis](https://www.curseforge.com/minecraft/mc-mods/diegesis)** | 六部位检查、设备槽与背包自动检测。beta.37 需要 NeoForge 21.1.253+。 |

### 模组链接汇总

| 模组 | CurseForge 链接 |
|---|---|
| DGH（无伤大雅） | https://www.curseforge.com/minecraft/mc-mods/dont-get-hurt |
| Carry On | https://www.curseforge.com/minecraft/mc-mods/carry-on |
| Diegesis | https://www.curseforge.com/minecraft/mc-mods/diegesis |
| Cinematic Interactions | https://www.curseforge.com/minecraft/mc-mods/cinematic-interactions |
| Vic's Point Blank | https://www.curseforge.com/minecraft/mc-mods/vics-point-blank |
| Ragdollified | https://www.curseforge.com/minecraft/mc-mods/ragdollified |

---

### 安装与配置

1. 将 `dgh-compat-2.4.62.jar` 放入 Minecraft 的 `mods` 文件夹中。
2. 安装 Minecraft 1.21.1 对应的 **DGH 1.3.4.2** 和 **NeoForge 21.1.244+**。义体手术和可选的 Cloth Config 配置界面由 DGH 本体提供。
3. 可选联动模组（**Player Corpses**、**Carry On**、**Ragdollified**、**Point Blank** 等）在安装后会被模组自动识别并启用对应兼容逻辑。
4. 安装 Cloth Config 后，可从模组列表的 DGH 条目打开配置页。没有 Cloth 时可在 `config/dgh-compat-client.toml` 中将 `priority.operatingBed` 设为 `CINEMATIC` 或 `DIEGESIS`。
5. Diegesis 中，背包内的健康探测仪解锁详细症状，血液分析仪独立提供血液报告。将设备或书与笔左键放入底部前三格，清空光标后右键取回。

---

### 源码构建

#### 环境要求
- **JDK 21**
- 工程自带的 Gradle Wrapper 和 [README.txt](README.txt) 中列出的本地依赖

#### 构建命令
```bash
# Windows
build-local.cmd

# Linux / macOS
./gradlew clean assemble sourceBundle verifyBridge
./gradlew -PbridgeServerTests runBridgeServer
```
构建产物将保存在 `build/libs/` 与 `build/distributions/` 目录下。

---

### 许可证
本项目沿用原模组 **DGH（无伤大雅）** 的开源协议，采用 **GNU Lesser General Public License v3.0（LGPL-3.0）** 发布。

兼容桥是需要链接 DGH 的衍生作品，因此同样遵循 LGPL-3.0，以保持与上游项目的许可证兼容性。

完整协议文本见仓库中的 [LICENSE](LICENSE) 文件，或在线阅读：<https://www.gnu.org/licenses/lgpl-3.0.html>。