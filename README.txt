DGH Integrations 2.4.58
Minecraft 1.21.1 · NeoForge 21.1.230 · Java 21

构建与验证
在工程目录运行 build-local.cmd。脚本离线编译、生成模组和源码包，并执行 verifyBridge。模组输出在 build/libs，源码包输出在 build/distributions。静态检查不会启动游戏。
编译依赖及默认路径见 build.gradle 的 verifyLocalDependencies。源码包不含第三方 JAR。可用 -PdghJar 和 -PpointBlankJar 指定已有 JAR。编译使用 DGH 1.3.3.21（mc1.21.1-neoforge，2dae469）。运行时在具备身体功能 API 的版本注册义体适配器。

配置与健康更新
DGH 1.3.3.20 自行注册 Cloth 配置页。兼容桥提供缺少的英文配置文字。需要该界面时安装 Cloth Config。
义体手术完成后由 CompatBridge.afterSurgery 标记并同步 DGH 数据。身体和医疗设备按 DGH 的服务端 tick 推进。尸体由 CorpseLifecycleMixin 绑定死亡病历和显示数据。

停滞袋与搬运
安装 NeoSync 时，手持停滞袋右键完整克隆体舱室，在舱旁生成无名地面袋。使用 Carry On 搬运，抱着袋右键空舱即可放回。旧版物品仍可落地或放回空舱。
安装 Carry On 时，空手潜行可搬运已装袋的对象。装袋尸体转移到手术床后，再次交互可手术；活体伤员先拆袋再治疗。
医疗尸体由 surgical_corpse 实体保存独立病历。安装 Ragdollified 和 Zarith 时，倒地实体可跟随原生物理姿态。

维护入口
CompatMod 注册事件和可选集成。HealthMixin 绑定 DGH 病历，CompatBridge 与 LimbBridge 对接义体数据。NeoSyncBags 和 PackedCloneEntity 管理克隆体从舱室、物品到地面实体的转换。布娃娃服务端逻辑在 integration/NativeRagdollBodies，客户端逻辑在 client/NativeRagdollClient。
历版变更见 CHANGELOG 文件。游戏内渲染、多人交互和搬运手感需在实际模组组合中验证。
