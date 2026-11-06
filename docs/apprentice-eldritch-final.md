# 学徒法典邪术收尾

基线：Iron & Nouveau 0.17.45，同一发行包内可选联动；实际 Apprentice Codex 1.0.1 Neo / Forge JAR；Core 固定 `a74ee1c8073a12ee38a7fa3fcf53ef3742232bcb`（0.1.52），保持只读。

本批接入色彩转换、回响施法、异界透镜和灵魂转化。九种邪术均已提供手动表达，学徒法典 94 种注册法术均已覆盖；这指实现覆盖，不表示全部客户端和全部组合已经运行验证。

## 装备辅助魔符

三种都是 Tier 1 玩家实用效果，可由 Ars 施加给自身或友方玩家。装备、接收状态、层数上限、可用模组和原生施法条件均由本体决定。位置、敌方和非玩家接收者失败且不收费；实际原施法者付 Mana，接收者提供装备并获得原生状态／恢复。

| 魔符 | 原生条件与行为 | 配方材料（另加魔源宝石） |
| --- | --- | --- |
| 色彩转换 | 手持粉彩法杖，获得原生 600 tick 接收状态。随后一次原生 Iron 施法被接收事件截取，改写法杖颜色与学派亲和，保留粒子、声音、反馈和双手法杖支持。 | `apprenticecodex:pastel_staff` |
| 回响施法 | 手持多重回响法杖，按原生配置叠加 300 tick 回响状态。后续通过该法杖施放原生 Iron 法术时，由本体完整处理回响队列、间隔、Mana、攻击／状态修饰、取消和最终冷却。满层或缺装备不收费。 | `apprenticecodex:multicast_echo_staff` |
| 灵魂转化 | 原生 Malum 联动已启用，玩家装备魔力灵魂转换器且确有法杖蓄能债务，调用原生恢复操作与同步。未安装 Malum 时走原生关闭条件，不生成配方，不加载 Malum 的实现类。注册身份保留，便于安装组合改变后兼容既有 ID。 | `apprenticecodex:mana_soul_transducer` |

色彩转换／回响施法的后续接收和重放对象是原生 Iron 法杖施法，**不将它们扩写为任意 Ars 编排的改色或重放系统**。这保留其本体装备能力边界；没有用一个相似名称的自制效果替代原功能。也不虚构增幅／减弱、扩散或时效支持。

## 异界透镜

- Tier 1 玩家实用效果，沿用对应原生卷轴＋魔源宝石。自身／友方玩家按该玩家视线选面；方块位置入口由原施法者作为观察者。只有近处、可见、无遮挡的原生合格实心方块表面可以展开，原生 8 格选点、面与位置校验、空气条件及固体表面要求保留。额外尊重世界边界与玩家使用权限。
- 使用本体 `OtherworldLensCastData`、目标安全校验、`onServerPreCast`、每 tick 验证和 `onServerCastComplete`，实际临时方块与原生 SessionManager 一并建立。既有原生方块外观、动画纹理、窗口表现及孤立方块清理仍由本体提供。
- 使用 Conflux 会话及私有 `MagicData`，不覆盖真实 Iron 施法。默认维持 300 tick，延长／缩短时效可改变；启动付一次原生费用，随后每 10 tick 从原付款者的选定 Mana 池支付一次。失效先校验再付款，到期、空蓝、破坏、远离、死亡、掉线、换维度或会话取消均关闭。
- 原生全局取消入口在当前私有透镜作用域内只取消透镜会话；本体完成回调的全局施法清理沿用已有 ApprenticeChannelScope 防护。结束时按原生 expected session UUID 清理，旧会话不会移除新窗口，也不会删除其他方块替换后的内容。
- 选点只替换原生安全校验中的 crosshair 查询，实际射线仍从观察者眼部沿 Ars 选点验证，并限制距离、可见面、位置误差与已加载区块；没有临时改玩家朝向。关闭遇到未加载区块时不重新加载它，原生 orphan check 在区块回来后清理遗留方块。
- 客户端单独接收带会话 token／观察者／维度／剩余时长的显示租期，接入本体 `OtherworldLensClientController` 的判定，复用本体 smart-cull 关闭／恢复。不伪造 Iron 的全局 casting 状态。旧 token 的结束包不会关闭新窗口，换世界或断线后租期失效。
- 沿用原生玩家持续施法移动限制及本附属独立开关。无原生基础等级强度变化，不声明增幅、减弱或扩散。Forge 自定义网络协议由 3 增为 4，客户端／服务端须使用同一构建。

## 平台差异

学徒法典 1.0.1 Forge 的 SoulConversion 原生 `isEnabled` 与前置校验固定返回 false，没有 Neo 的 Malum `needsRecovery/recoverFully` 接口。本附属在 Forge 保持其关闭，不注册可制作配方、不显示为可用 Ars 魔符；Neo 使用原生蓄能恢复。两端保留同一注册 ID，不伪造另一种恢复行为。

## 验证

新增八项 Neo 定向用例：手动注册／真正的装备配方、粉彩法杖双手原生接收、回响装备与满层、Malum 缺席安全门槛、透镜原生寿命与持续付费、空蓝清理与其他 Iron 施法隔离、旧会话与新窗口隔离、替换方块保留、远处／遮挡／非合格表面拒绝（部分检查合并在同一用例）。

原生装备辅助部分只给本体入口提供 Ars 表达；Malum 实际恢复正向路径仍须在安装它的环境观察。专用服务器测试不能代替客户端 smart-cull、窗口画面、粉彩粒子和原生法杖回响队列的人工观察。

构建／实际运行／部署结果见 `apprentice-eldritch-final-build.json`。`tools/check_apprentice_eldritch_final.py` 核对实际发布 JAR 的入口签名、Forge 发行映射、最终包资源／网络类／许可及素材边界。

本次交付：双版本构建与最终包检查通过；八项新用例与上批六项均已编译，但未运行。可用内存持续低于 1GB、最终检查约 0.3GB，未为测试强行启动新 JVM。已替换万法归一，无备份、无 CF 发布；精确哈希见构建记录。

后续可将两个 namespace 一起传给 `-PgameTestNamespaces=irons_nouveau_apprentice_eldritch_final,irons_nouveau_apprentice_moon_transcription`，只启动一次 `:runGameTestServer -PwithApprentice=true -PgameTestHeap=800m`。客户端窗口画面与 Malum 正向恢复仍需对应环境观察。
