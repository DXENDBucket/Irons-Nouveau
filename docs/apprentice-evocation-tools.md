# 学徒法典：唤魔工具与炮塔

基线：Iron & Nouveau 0.17.45；学徒法典 Neo/Forge 1.0.1；Core 固定 `a74ee1c8073a12ee38a7fa3fcf53ef3742232bcb`（0.1.52），没有修改 Core。

| 魔符 | 执行对象 | 实现与边界 |
| --- | --- | --- |
| 自动炮塔 `auto_turret` | 命中位置的可支撑表面 | 原生 PlacementHelper、AutoTurretEntity、弹匣、蓄能、索敌、命中位置同步、声音和补弹反馈；主人消失／死亡、空弹延迟销毁仍由原生处理 |
| 随行宝箱 `companion_trunk` | 自身／友方玩家 | 原生玩家储物能力与 CompanionTrunkManager；再次施放收回空箱，装物时仅能召回远箱；不添加临时召唤物租期 |
| 召唤单手剑 `bound_sword` | 自身／友方玩家 | 原生 BoundSwordManager、原物品暂存、双持联动、召唤伤害与玩家重施清理；Ars 延长时效修改原生到期时间 |
| 召唤战弓 `bound_bow` | 自身／友方玩家 | 原生 BoundBowManager、原物品归还、附魔、弹药／箭袋、拉弓和造箭；Ars 延长时效修改原生到期时间 |

全部为效果魔符，Tier 1，沿用对应卷轴＋魔源宝石的动态抄写台配方。官方中文名称和原模组图标直接引用，补充中英文说明及 Instinct 能力提示。没有复制上游资源。

## 资源与生命周期

炮塔在最终放置位置检查边界、已加载区块、支撑、碰撞、玩家放置权限和已有炮塔。费用支付一次；不人为改成周期付费或定时失效。补弹保留原生费用、完整弹匣与反馈，但使用创建它的施法账户；满弹、非主人、余额不足均不补弹扣费。原生逐 tick 逻辑复用已有 CelestialOrigin，使索敌与伤害过滤遵循 Conflux 友军关系并保留原始伤害归属。

随行宝箱只接受玩家受术者。库存、死亡掉落、跨维度重新出现、重登和归属由原生管理器／事件管理；不加入 EffectResources 的过期清理。满箱不能收回时返回失败、不支付成功费用；远处满箱成功召回视为成功施法。

剑、弓必须使用受术玩家真实 MagicData 与原生状态，不能用脱离玩家的临时 MagicData，否则原生到期／重登回收无法可靠运行。已有同一种召唤武器时拒绝重复授予，不收费；换成另一种仍由原生管理器回收旧武器并归还原物品。延长只作用于本次 Ars 授予期间读取的原生持续时间。原生二次施法属于召回，冷却不按可攻击次数折算。物品原生丢弃、移动和清理规则不改。

Ars 授予的战弓具有物品标记，造箭扣费读取持弓者的配置账户，而授予武器的费用、等级、法强来自原施法者。未标记的原生战弓行为不变。原生 `use`／`releaseUsing` 完整执行，保留箭袋、附魔、事件、动画、声音和实际箭实体。服务端造箭付款失败时阻止发射；若其他模组在原生 ArrowLoose 事件内耗尽资源，原生已执行的拉弓／耐久反馈没有回滚。这是极小的事件竞争边界，不复制整个原生发射实现。

新增非玩家 `SUMMON_DAMAGE` 属性注册，避免怪物施法给友方玩家授予剑／弓时，原生读取召唤伤害属性报错。不能把武器授予普通生物；玩家物品暂存能力仍是明确限制。

## 验证

- Neo `:build :compileGameTestJava` 通过；Forge `:jarJar :reobfJarJar :sourcesJar` 通过。
- 对实际两个原模组 JAR 检查管理器签名、属性／字段、同步入口及原生发射操作数；最终发行包检查语言、提示、图标路径、Mixin 类、许可、pack.mcmeta 和 Forge refmap。
- Forge `BoundBowItem` 显式选择 `use / m_7203_`、`releaseUsing / m_5551_`；发射操作数保持 remap，确认 `Level.addFreshEntity -> m_7967_` 写入最终 refmap。
- 新增四项待运行 GameTest：注册与不支持受术者、武器暂存归还和重复付费、炮塔弹匣与账户、宝箱装物拒收及空箱收回。**仅编译，未执行。**
- **没有启动 Minecraft，客户端画面／武器换装／宝箱菜单未人工验证。** 下一次有内存再跑上述生命周期用例和专用服务器可选依赖启动；不要把静态成功当作运行成功。

检查命令：`tools/check_apprentice_evocation_tools.py --platform <neoforge|forge> --artifact <最终 JAR> --javap <Java 21 javap>`。

构建、部署哈希见 `apprentice-evocation-tools-build.json`。未发布 CurseForge。
