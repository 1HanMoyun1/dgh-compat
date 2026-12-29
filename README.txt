DGH Integrations 2.4.62
Minecraft 1.21.1 · NeoForge 21.1.244 · Java 21

构建与验证
在工程目录运行 build-local.cmd。脚本离线编译、生成模组和源码包，并执行 verifyBridge。模组输出在 build/libs，源码包输出在 build/distributions。静态检查不会启动游戏。
编译依赖及默认路径见 build.gradle 的 verifyLocalDependencies。源码包不含第三方 JAR。可用 -PdghJar 和 -PpointBlankJar 指定已有 JAR。编译和检查使用 DGH 1.3.4.2 NeoForge 1.21.1。义体手术和 Cloth 配置由 DGH 本体提供。

停滞袋与搬运
安装 NeoSync 时，手持停滞袋右键完整克隆体舱室，在舱旁生成无名地面袋。使用 Carry On 搬运，抱着袋右键空舱即可放回。旧版物品仍可落地或放回空舱。
安装 Carry On 时，空手潜行可搬运已装袋的对象。装袋尸体转移到手术床后，再次交互可手术；活体伤员先拆袋再治疗。
医疗尸体由 surgical_corpse 实体保存独立病历。安装 Ragdollified 和 Zarith 时，倒地实体可跟随原生物理姿态。

维护入口
CompatMod 注册事件和可选集成。HealthMixin 绑定 DGH 病历。NeoSyncBags 和 PackedCloneEntity 管理克隆体从舱室、物品到地面实体的转换。布娃娃服务端逻辑在 integration/NativeRagdollBodies，客户端逻辑在 client/NativeRagdollClient。
历版变更见 changelogs/ 目录。游戏内渲染、多人交互和搬运手感需在实际模组组合中验证。

手术床界面优先级 / Operating bed priority
DGH → 配置 → 优先级 → 手术床界面。设置按客户端保存，下次打开手术床生效。
config/dgh-compat-client.toml 中 [priority] 下的 operatingBed 可选 "CINEMATIC"（默认）或 "DIEGESIS"。
仅安装一个界面时自动选择它。都未安装时使用 DGH 原生界面。无 Cloth 时可在退出游戏后编辑 TOML。
新增编译依赖放入 libs/，文件名及校验值见 libs/DEPENDENCIES.sha256。运行时这两项均可选。
Cloth Config 15.0.166 NeoForge and Diegesis 1.0.0-beta.37 NeoForge are optional at runtime.
Use NeoForge 21.1.253+ for this Diegesis build.

手术床操作 / Operating bed controls
手术床禁用原版睡眠。Diegesis 下右键手术床或床上活体患者进入同一俯视场景，自救与治疗他人共用镜头。电影化交互视角保持原样。
悬停六个部位卡查看症状。空手右键检查，拿医疗用品右键使用，H 打开完整面板。健康探测仪与血液分析仪放在背包内自动生效，血液报告可点击翻页。
底部前三格供呼吸气囊、自动心肺复苏器和书与笔使用。拿起物品左键放入，清空光标后右键取回。后两格显示检测仪状态。
Vanilla sleep is disabled on operating beds. In Diegesis, right-click the bed or its living patient. Self-care and treating others share one overhead view. Cinematic camera behavior is unchanged.
Hover over a body card for symptoms. Right-click empty-handed to examine, or with a medical item to treat. H opens the full menu. Carry scanners for detailed symptoms and a separate blood report. Click the report to page through results.
Left-click to attach a breathing bag, AutoPulse or book and quill. Right-click with an empty cursor to retrieve it. The last two slots show scanner availability.

2.4.62 联动依赖 / Optional integrations
编译使用 Carry On 2.2.8，verifyBridge 使用 NeoSync 1.21.1-1.7.11 核对五类仓室和同步接口。请按 libs/DEPENDENCIES.sha256 提供对应 JAR。
布娃娃联动适配 Ragdollified 1.2.2。由 Ragdollified 声明 Zarith 依赖，兼容桥无需单独限制 Zarith 版本。
Carry On 2.2.8 is used for compilation and NeoSync 1.21.1-1.7.11 for bytecode checks. Both integrations are optional in game.

服务端测试 / Server checks
运行 gradlew.bat --offline -PbridgeServerTests runBridgeServer，在 build/bridgeServer 内加载打包后的兼容桥、DGH 和测试模组。测试无需客户端，不读取玩家存档。测试模组只用于验证，不随发行 JAR 分发。
Use ./gradlew -PbridgeServerTests runBridgeServer to run the packaged bridge with DGH and a test fixture in build/bridgeServer. This task starts only the GameTest server. The fixture is excluded from the release JAR.
