# DGH Compatibility Bridge 2.4.56

Minecraft 1.21.1 · NeoForge 21.1.230 · Java 21

## 中文

- **NeoSync 克隆体**：手持装袋的克隆体，右键有足够空间的地面即可平放。空手右键收回整袋，再右键空舱即可放回。地面模型使用活体的绿色加号，放置、搬运和读档均沿用袋中保存的克隆体身份、库存和扩展数据。
- **手术与伤势更新**：义体手术完成时，兼容桥标记并同步病历。伤势和医疗设备按 DGH 的服务端 tick 推进，尸体单独绑定死亡病历和显示数据，避免额外推进一次身体更新。
- **配置与翻译**：DGH 1.3.3.20 自行注册 Cloth 配置页。兼容桥移除了重复的注册，并补齐 47 个英文配置文本。需要可视化配置页时，请同时安装 Cloth Config。
- **验证范围**：离线构建和 `verifyBridge` 已通过，新增检查覆盖健康更新、手术同步和地面克隆体的存取路径。编译使用 DGH 1.3.3.15 JAR，另行核对了 1.3.3.20 源码。未进行游戏内测试。

## English

- **NeoSync clones.** Right-click clear ground to place a bagged clone. Right-click it with an empty hand to pick it up, then use the bag on an empty chamber to return the clone. The bag shows the green cross for a living patient and preserves the clone’s identity, inventory and extension data through placement, transport and world saves.
- **Surgery and injury progression.** Completing cyberware surgery now marks the medical record for synchronization. DGH advances injuries and equipment on its normal server tick. Corpses bind their medical records and display data separately, avoiding an extra physiology update.
- **Configuration and localization.** DGH 1.3.3.20 registers its own Cloth configuration screen. The bridge removes its duplicate registration and supplies 47 missing English configuration strings. Install Cloth Config if you want the in-game settings screen.
- **Verification.** The offline build and `verifyBridge` passed, including checks for health updates, post-surgery synchronization and ground-clone persistence hooks. The bridge was compiled against the DGH 1.3.3.15 JAR and checked against the 1.3.3.20 source. In-game behavior was not tested.

**JAR SHA-256** `cac8b5fb39e787be7cfe8db2e4f3a05690e821a008a3364e3e71ef99bef6cbe7`
