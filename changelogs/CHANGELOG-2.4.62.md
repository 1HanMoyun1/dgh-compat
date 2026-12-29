# DGH Compatibility Bridge 2.4.62

Minecraft 1.21.1 · NeoForge 21.1.244+ · Java 21 · DGH 1.3.4.2

## 中文

### 更新内容

- **手术床**禁用原版睡眠，保留治疗躺姿和担架操作。使用 Diegesis 时，右键手术床或床上存活患者均进入治疗场景。自救和治疗他人共用俯视镜头，电影化交互保留原有视角。
- **六个部位**分别显示症状。空手右键检查，手持医疗用品右键治疗并查看结果。按 **H** 打开完整的 DGH 健康面板。
- **检测与设备**按背包中的仪器自动生效。默认只显示目视症状，健康探测仪解锁详细伤情，血液分析仪独立提供可翻页的报告。底部前三格用于呼吸气囊、自动心肺复苏器和书与笔，左键放入，清空光标后右键取回。
- **同步优化**改用当前伤情判断症状，避免新伤或治疗后的显示延迟。相同的报告不再每次重发，设备变化后会重新核对。切换患者或关闭菜单时清除缓存。
- **联动更新**支持 Carry On 2.2.8 和 NeoSync 1.7.11 的五类仓室，移除阻止 Zarith 0.4.0 加载的旧限制。Zarith 版本由 Ragdollified 的依赖声明管理。

### 安装与升级

替换旧兼容桥 JAR，保留现有配置。多人游戏请同步更新服务端和客户端。Diegesis 1.0.0-beta.37 需要 NeoForge 21.1.253+。只安装一种界面时自动选用，两种都安装时默认选用 Cinematic Interactions，可在 DGH 的 Cloth 配置页「优先级」中切换。未安装 Cloth 时，可在 `config/dgh-compat-client.toml` 的 `[priority]` 下设置 `operatingBed` 为 `DIEGESIS` 或 `CINEMATIC`。

从 2.4.58 或更早版本升级前，请先在旧版取回暂存或封装在肢体物品中的义体，并备份存档。新版不读取旧桥的义体数据。

### 验证

Java 21 离线构建、静态回归和三项隔离 NeoForge GameTest 通过。覆盖手术床禁睡、检测仪组合与伤情刷新、村民患者的设备和病历装卸、旧菜单与离床校验。未启动客户端。

## English

### Changes

- **Operating beds** no longer trigger vanilla sleep. Treatment poses and stretcher handling remain available. With Diegesis, right-click the bed or its living patient to enter the same overhead view for self-care and treating others. Cinematic Interactions keeps its existing camera.
- **Six body cards** display symptoms. Right-click empty-handed to examine or use a medical item to treat the selected part and see the outcome. Press **H** for the full DGH health screen.
- **Scanners and equipment** work from your inventory. Visual clues are the default. A health scanner unlocks detailed findings and a blood analyzer independently adds a paged report. Left-click the first three slots to place a breathing bag, AutoPulse or book and quill. Right-click with an empty cursor to retrieve them.
- **Report synchronization** now reads current conditions so symptoms update promptly after injury or treatment. Duplicate reports are suppressed between periodic refreshes. Equipment changes trigger reconciliation and each menu has its own cache.
- **Integrations** cover Carry On 2.2.8 and five NeoSync 1.7.11 chamber types. The old version pin blocking Zarith 0.4.0 has been removed. Ragdollified declares the required Zarith version.

### Installation and upgrades

Replace the previous bridge JAR and keep your configuration. Update both ends for multiplayer. Diegesis 1.0.0-beta.37 requires NeoForge 21.1.253+. A single installed interface is selected automatically. With both installed, Cinematic Interactions is the default. Choose the interface in the **Priority** tab of the DGH Cloth settings. Without Cloth, set `operatingBed` under `[priority]` in `config/dgh-compat-client.toml` to `DIEGESIS` or `CINEMATIC`.

Before upgrading from 2.4.58 or earlier, retrieve suspended implants and those packed in limb items using the old version, then back up your world. The bridge no longer reads legacy implant data.

### Verification

The Java 21 offline build, regression checks and three isolated NeoForge GameTests passed. They covered sleep prevention, scanner combinations and injury updates, equipment and chart transfers on a villager, stale menus and undocked patients. No client was launched.
