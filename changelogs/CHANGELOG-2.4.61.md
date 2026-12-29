# DGH Compatibility Bridge 2.4.61

## 中文

测试环境为 Minecraft 1.21.1、NeoForge 21.1.268、DGH 1.3.4.2。请用新 JAR 替换 2.4.60，保留现有配置。

- 修复 Zarith 0.4.0 被兼容桥拒绝加载的问题。Zarith 版本由 Ragdollified 的依赖声明管理，兼容桥仍需检测到两个模组才启用布娃娃功能。无需降级至 0.3.0。
- 使用 Carry On 2.2.8 编译。抱着封装克隆体回仓时直接读取携带物内容，减少复制。普通空手点击不再查询搬运数据。
- NeoSync 1.7.11 的手动壳体存放仓、零点壳体培育仓和零点壳体存放仓加入停滞袋交互。保留普通培育仓和存放仓的处理。
- 将 Cinematic 专用的工作站注册及自疗渲染代码从共用入口分离。仅启用 Diegesis 时无需再启用 Cinematic。
- 已执行离线编译与静态接口检查。未启动游戏，需实测倒地布娃娃、手术床和克隆体回仓。

## English

Target profile with Minecraft 1.21.1, NeoForge 21.1.268 and DGH 1.3.4.2. Replace the 2.4.60 JAR and keep your existing configuration.

- Remove the bridge's exact Zarith 0.3.0 pin that blocked 0.4.0. Ragdollified declares the library requirement. The bridge still checks for both mods before enabling ragdolls.
- Compile against Carry On 2.2.8. Read carried clone data directly on return and skip carry lookups for unrelated empty-hand clicks.
- Support NeoSync 1.7.11 manual shell storage, zero-point shell constructors and zero-point shell storage alongside the two standard chambers.
- Separate Cinematic station registration and self-treatment rendering from the shared bed code for Diegesis-only installations.
- Offline build and static checks completed. Ragdoll behavior, bedside treatment and clone transfers still need in-game testing.
