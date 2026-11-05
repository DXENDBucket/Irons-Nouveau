# 学徒法典：唤魔枪刃

基线：Iron & Nouveau 0.17.45；学徒法典 Neo/Forge 1.0.1；Core 固定 `a74ee1c8073a12ee38a7fa3fcf53ef3742232bcb`（0.1.52），本批不修改 Core。

| 魔符 | 表达 | 保留的原生行为 |
| --- | --- | --- |
| 静默刺客 `silent_assassin` | 效果，一次狙击 | 原生完成回调、辅助瞄准、爆头倍率、几乎满血目标额外倍率、满足条件击杀后清除附近对原施法者的警觉、枪口焰／曳光／命中粒子／后坐同步 |
| 致命突袭 `lethal_assault` | 效果，三连发 | 原生步枪实体，在第 5／8／11 tick 发射，第 20 tick 清除；每发重新按当前锚点方向瞄准；原生曳光、后坐、音效和反魔法销毁 |
| 风神 `fujin` | 持续效果 | 原生刀实体第 10 tick 起每 5 tick 挥刀，交替动画、刀刃拖尾、原生风刃实体、宽幅扫掠判定、墙体遮挡、原生目标去重、飞行末端收缩消散 |

三个魔符均支持自身、友军、位置＋方向。敌人不能作为有益执行者，失败不付费。无新增体术互斥规则；风神使用与已有持续枪械相同的 channel、移动限制与清理流程。全部 Tier 1，官方名称与原生图标，真实动态卷轴＋魔源宝石抄写台配方，三份 Instinct 提示，中英文描述。

## 共用执行与费用

复用 `GunBinding`／`GunExecution`／`GunAdapter`，新增三种 GunKind。锚点取实际受术者的头部方向，位置执行使用来向／固定方向；伤害归属、法强与付款保留原施法上下文。

- 静默刺客使用原生 `onCastCompleteWithWeapon` 执行伤害和开火，不抄写一套爆头公式。原生 LONG 吟唱继续由 Conflux 的主动施法入口按配置和吟唱缩减计算；触发后的武器不会再重复一遍 50 tick 蓄力。**原生持枪蓄力期间的瞄准圈不重放**，吟唱期间显示统一吟唱提示；开火模型、后坐、曳光和命中特效继续由原生实体／网络包处理。
- 致命突袭一次支付完整三发费用，使用原生 1.5 秒基础冷却，不是限时重施，所以不按三次重施缩短冷却。
- 风神基础持续为原生 100 tick，延长时效可延长；每 10 tick 支付一次原生 mana pulse，启动费用覆盖首个周期。空蓝、所有者／受术者失效、会话关闭会删除刀实体；已经支付并射出的风刃沿原生生命周期结束。
- 风神延续原生每枚风刃的命中目标记录、10 格有效距离和宽幅判定，不假装成普通窄弹射物。本批未额外注册风刃弹射物替换版。
- 普通直接伤害与风刃通过现有 Conflux 伤害上下文处理，保持原生伤害类型。新增风刃标记只用于传递友军过滤上下文，不改变无标记的原生法术。

## 一并修复的辅助瞄准路径

实际 1.0.1 JAR 中，`SummonedFirearmTools.resolveAssistedAim` 并不调用已有 `RaycastTools`，而是直接读施法者的视线、插值眼睛位置和包围盒。只接 RaycastTools 无法保证静默刺客以及已有“开火指令”从友军／位置正确瞄准。

本批仅在 GunBinding 作用域内替换这三个几何输入，保留原生方块截断、实体辅助命中与爆头位置判断。另给同一作用域的 CombatTools 目标过滤增加 Conflux 友军判断；不会移动原施法者，也不改无作用域的原生法术。

风神原生刀会每 tick 从 owner 读取身体 yaw/pitch，因此单独接为同一 GunBinding 的锚点 yaw/pitch。原生生成斩击时传递上下文，子弹体独立飞行后仍过滤施法者及受术友军。

## 验证与交接

- Neo `:build :compileGameTestJava`、Forge `:jarJar :reobfJarJar :sourcesJar` 成功。
- 对实际 Neo/Forge 原模组 JAR 核对三种法术及实体签名、native callbacks、资源、特效同步入口和六个 Minecraft 调用操作数。
- Forge 最终 refmap 确认 `getYRot / getXRot / addFreshEntity` 及 `getViewVector / getEyePosition / getBoundingBox` 的 SRG 映射；风刃 tick 显式包含 `tick / m_8119_`。新增 Mixin 均可选 `@Pseudo`。
- `check_apprentice_evocation_weapons.py` 两平台通过；既有 `check_apprentice_gun_hooks.py` 两平台通过。
- 五项新增 GameTest **仅编译，未运行**：注册／敌方执行失败、友军狙击爆头、位置狙击、原生三连发节奏、风刃朝向与空蓝清理。
- **没有启动游戏；客户端模型、枪口／曳光／风刃拖尾未人工验证。** 原有开火指令友军／位置行为也需要下一次运行回归检查。

检查命令：`tools/check_apprentice_evocation_weapons.py --platform <neoforge|forge> --artifact <最终 JAR> --javap <Java 21 javap>`。
构建与部署哈希见 `apprentice-evocation-weapons-build.json`。未上传 CurseForge。

后续唤魔候选仍有：齐射火铳、搜寻信标、驯兽口袋、刃舞者、线性建造、呼唤扫帚；需要分别核对原生持续召唤、玩家物品／目标存储和互动生命周期。
