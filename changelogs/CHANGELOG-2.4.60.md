# DGH Compatibility Bridge 2.4.60

## 中文

适用于 Minecraft 1.21.1、NeoForge 21.1.244+ 和 DGH 1.3.4.2。Diegesis 1.0.0-beta.37 需要 NeoForge 21.1.253+。

- 在 DGH 的 Cloth 配置页新增「优先级」选项卡。双装时默认使用 Cinematic Interactions，可以改选 Diegesis。只装一个时自动使用已安装的界面，均未安装时保留 DGH 原生交互。
- 直接右键手术床方块进入 Diegesis 场景。右键身体部位使用主手或光标上的医疗用品。按 H 转到 DGH 的完整健康面板，继续使用原生器官手术。
- 复用 DGH 的患者菜单和服务端治疗逻辑。限制场景操作只能作用于当前手术床菜单，减少重复的担架搜索和角色、护甲渲染时的肢体状态读取。
- 测试版。请在游戏内验证双模组切换、四向床位的点击位置、多人治疗及退出后的视角恢复。

## English

For Minecraft 1.21.1, NeoForge 21.1.244+ and DGH 1.3.4.2. Diegesis 1.0.0-beta.37 requires NeoForge 21.1.253+.

- The Priority tab in DGH Cloth settings selects the operating bed interface. Cinematic Interactions is the default when both are installed. A single installed interface is selected automatically. With neither installed, DGH handles the bed.
- Right-click the bed block to enter the Diegesis scene. Right-click a body part to apply the medical item on the cursor or in the main hand. Press H to continue in the full DGH health screen for organ surgery.
- Reuse the patient menu and server treatment logic. Limit scene actions to the current bed menu, avoid redundant stretcher searches and read limb flags once per model or armor pass.
- Test build. Switching interfaces, targeting all four bed orientations, multiplayer treatment and camera restoration still need in-game testing.
