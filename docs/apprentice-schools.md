# Apprentice’s Codex：按原生流派手动适配

基线：学徒法典官方 1.0.1；Iron & Nouveau 0.17.45；固定 Core `a74ee1c8073a12ee38a7fa3fcf53ef3742232bcb`（0.1.52）。

目标是逐流派处理全部适合的原生能力，不以通用自身 fallback 计作手动完成。保留 `glyph_native/apprenticecodex/*` ID。下表来自 Neo 发行包注册表与实际流派常量；包括装备专属能力，不等于 94 种可制作卷轴。

每项交付包括：原生服务器载荷和客户端表现；实际施法者/执行者/归属；触发资源与吟唱冷却；增强、配方和图标说明；Instinct 能力提示；需要的定向验证。待审条目不注册手动空壳，也不声明未经验证的 AI 使用资格。

## 进度

全部 94 种原生法术已有手动表达；条件性装备／可选模组能力保留原生门槛。具体测试与客户端验证边界按各批记录，不将实现覆盖等同于全组合验证。

### blood

| 法术 | ID | 状态 |
| --- | --- | --- |
| 彼岸之花 | `apprenticecodex:higanbana` | 原地四连斩/吸血已接入；Neo 定向测试通过，Forge 编译通过；待客户端验证 |
| 迷雾形态 | `apprenticecodex:mist_form` | 自身/友军原生状态，NPC 缓降、踏水、穿隙与隐藏渲染已接入；Neo 定向测试通过，Forge 编译通过 |
| 血之烙印 | `apprenticecodex:blood_brand` | 原生苦无/挂印/死亡爆发已接入；Neo 定向测试通过，Forge 编译通过；待边界与客户端验证 |
| 鲜血之箭 | `apprenticecodex:bloody_arrow` | 已接入原生弹体替换；Neo 3 项定向测试通过，Forge 编译通过；待补边界与客户端验证 |

### fire

| 法术 | ID | 状态 |
| --- | --- | --- |
| 热能加工 | `apprenticecodex:thermal_process` | 已手动接入，见 [火焰适配](apprentice-fire.md) |
| 魔法长矛 | `apprenticecodex:magic_spear` | 已手动接入，见 [火焰适配](apprentice-fire.md) |
| 匠艺轰击 | `apprenticecodex:artisan_smash` | 已手动接入，见 [火焰适配](apprentice-fire.md) |
| 燃烧喷流 | `apprenticecodex:combustion_jet` | 已手动接入，见 [火焰适配](apprentice-fire.md) |
| 引火 | `apprenticecodex:catch_flame` | 已手动接入，见 [火焰适配](apprentice-fire.md) |
| 热能斩击 | `apprenticecodex:thermal_slice` | 已手动接入，见 [火焰适配](apprentice-fire.md) |

### ice

| 法术 | ID | 状态 |
| --- | --- | --- |
| 冰霜符文 | `apprenticecodex:frost_rune` | 已手动接入，见 [冰霜适配](apprentice-ice.md) |
| 冰霜铭刻 | `apprenticecodex:inscribe_ice` | 已手动接入，见 [冰霜适配](apprentice-ice.md) |
| 永久冻土图腾 | `apprenticecodex:totem_of_permafrost` | 已手动接入，见 [冰霜适配](apprentice-ice.md) |
| 月之瞄准 | `apprenticecodex:lunar_aim` | 已手动接入，见 [冰霜适配](apprentice-ice.md) |

### lightning

| 法术 | ID | 状态 |
| --- | --- | --- |
| 天穹之刃 | `apprenticecodex:sky_edge` | 已手动接入，见 [雷电首批适配](apprentice-lightning.md) |
| 开火指令 | `apprenticecodex:commence_fire` | 已手动接入，见 [枪械与炮台](apprentice-guns.md) |
| 速射魔枪 | `apprenticecodex:quick_arms` | 已手动接入，见 [枪械与炮台](apprentice-guns.md) |
| 破敌霰弹 | `apprenticecodex:breaching_enemy` | 已手动接入，见 [枪械与炮台](apprentice-guns.md) |
| 弹幕洪流 | `apprenticecodex:bullet_stream` | 已手动接入，见 [枪械与炮台](apprentice-guns.md) |
| 飞弹发射器 | `apprenticecodex:fly_swatter` | 已手动接入，见 [枪械与炮台](apprentice-guns.md) |
| 雷霆冲击 | `apprenticecodex:shock` | 已手动接入，见 [雷电首批适配](apprentice-lightning.md) |
| 双枪杂技 | `apprenticecodex:dual_acrobat` | 已手动接入，见 [枪械与炮台](apprentice-guns.md) |
| 领域监视者 | `apprenticecodex:field_overseer` | 已手动接入，见 [枪械与炮台](apprentice-guns.md) |
| 紫电 | `apprenticecodex:shiden` | 已手动接入，见 [雷电首批适配](apprentice-lightning.md) |
| 雷电箭 | `apprenticecodex:lightning_arrow` | 已手动接入，见 [雷电首批适配](apprentice-lightning.md) |

### holy

首批四种已接入，见 [神圣首批适配](apprentice-holy.md)。其余机制与建议批次见 [神圣系审查](apprentice-holy-review.md)。

| 法术 | ID | 状态 |
| --- | --- | --- |
| 法师微光 | `apprenticecodex:mage_light` | 已手动接入，见 [神圣首批适配](apprentice-holy.md) |
| 方阵冲锋 | `apprenticecodex:phalanx_charge` | 已手动接入，见 [神圣防御法术](apprentice-holy-defense.md) |
| 魔力充能 | `apprenticecodex:mana_charge` | 已手动接入，见 [神圣持续法术](apprentice-holy-channels.md) |
| 力场护盾 | `apprenticecodex:force_field` | 已手动接入，见 [神圣防御法术](apprentice-holy-defense.md) |
| 邪恶感知 | `apprenticecodex:sense_evil` | 已手动接入，见 [神圣首批适配](apprentice-holy.md) |
| 星辉闪耀 | `apprenticecodex:illuminate_stellar` | 已接入完整效果，见 [星辉／融月](apprentice-celestial.md)；双版本构建／发行包检查通过，运行待验证 |
| 融月之力 | `apprenticecodex:unite_luna` | 已接入完整效果，见 [星辉／融月](apprentice-celestial.md)；双版本构建／发行包检查通过，运行待验证 |
| 秘术护盾 | `apprenticecodex:mystic_shield` | 已手动接入，见 [神圣防御法术](apprentice-holy-defense.md) |
| 神降临 | `apprenticecodex:divine_possession` | 自身／友军装备门槛增益，原生状态与粒子 |
| 魔力修复 | `apprenticecodex:mana_mending` | 已手动接入，见 [神圣持续法术](apprentice-holy-channels.md) |
| 巫师灯 | `apprenticecodex:wizardlamp` | 已手动接入，见 [神圣首批适配](apprentice-holy.md) |
| 偶像修复 | `apprenticecodex:idol_reconstruction` | 玩家自身／友军不死徽记持续修复，原生恢复与同步 |
| 神圣之箭 | `apprenticecodex:sacred_arrow` | 已手动接入，见 [神圣首批适配](apprentice-holy.md) |
| 锁定射线 | `apprenticecodex:lock_on_ray` | 已手动接入，见 [神圣持续法术](apprentice-holy-channels.md) |

### nature

十二种原生法术已全部手动接入；各批运行与客户端验证边界见具体记录。

| 法术 | ID | 状态 |
| --- | --- | --- |
| 复合药瓶 | `apprenticecodex:compound_phial` | 已手动接入，见 [自然药瓶收尾](apprentice-alchemy.md)；Neo 七项定向用例通过 |
| 迷你伐木工 | `apprenticecodex:tiny_lumberjack` | 已手动接入，见 [自然工具法术](apprentice-machines.md)；Neo 定向用例通过 |
| 恩泽之雨 | `apprenticecodex:graced_rain` | 已手动接入，见 [自然首批](apprentice-nature.md)；双版本构建/静态检查，运行待验证 |
| 地形平整 | `apprenticecodex:world_flatter` | 已手动接入，见 [自然工具法术](apprentice-machines.md)；Neo 定向用例通过 |
| 大地熔炉 | `apprenticecodex:earth_forge` | 已手动接入，见 [自然实用法术](apprentice-nature-tools.md)；Neo 四项定向测试通过 |
| 研磨转轮 | `apprenticecodex:grind_runner` | 已手动接入，见 [自然工具法术](apprentice-machines.md)；Neo 定向用例通过 |
| 宝藏占卜 | `apprenticecodex:treasure_divination` | 已手动接入，见 [自然实用法术](apprentice-nature-tools.md)；Neo 四项定向测试通过 |
| 治愈之花 | `apprenticecodex:healing_bloom` | 已手动接入，见 [自然首批](apprentice-nature.md)；双版本构建/静态检查，运行待验证 |
| 丰收之月 | `apprenticecodex:harvest_moon` | 已手动接入，见 [自然实用法术](apprentice-nature-tools.md)；Neo 四项定向测试通过 |
| 药剂提取 | `apprenticecodex:extract` | 已手动接入，见 [自然药瓶收尾](apprentice-alchemy.md)；Neo 七项定向用例通过 |
| 天堂铁拳 | `apprenticecodex:heavenly_fist` | 已手动接入，见 [自然首批](apprentice-nature.md)；双版本构建/静态检查，运行待验证 |
| 大地共鸣 | `apprenticecodex:terra_resonance` | 已手动接入，见 [自然首批](apprentice-nature.md)；双版本构建/静态检查，运行待验证 |

### ender

| 法术 | ID | 状态 |
| --- | --- | --- |
| 奥术爆轰 | `apprenticecodex:arcane_blast` | 已手动接入，见 [末影首批](apprentice-ender.md)；双版本构建／静态检查通过，运行待验证 |
| 奥术光束 | `apprenticecodex:arcane_beam` | 已手动接入，见 [末影首批](apprentice-ender.md)；双版本构建／静态检查通过，运行待验证 |
| 私人储物架 | `apprenticecodex:personal_shelf` | 已手动接入，见 [末影移动与储物](apprentice-ender-support.md)；原生玩家能力，双版本构建／静态检查通过，运行待验证 |
| 辅助之翼 | `apprenticecodex:assist_wings` | 已手动接入，见 [末影移动与储物](apprentice-ender-support.md)；原生玩家能力，双版本构建／静态检查通过，运行待验证 |
| 魔导书显形 | `apprenticecodex:manifestation_grimoire` | 已手动接入，见 [末影视角与使魔](apprentice-ender-utility.md)；双版本构建／静态检查通过，运行待验证 |
| 螳螂突袭 | `apprenticecodex:mantis_leap` | 已手动接入，见 [末影收尾](apprentice-ender-final.md)；双版本构建／静态检查通过，运行待验证 |
| 自动磁石 | `apprenticecodex:auto_magnet` | 已手动接入，见 [末影视角与使魔](apprentice-ender-utility.md)；双版本构建／静态检查通过，运行待验证 |
| 远程之眼 | `apprenticecodex:remote_eye` | 已手动接入，见 [末影视角与使魔](apprentice-ender-utility.md)；双版本构建／静态检查通过，运行待验证 |
| 魔力斩击 | `apprenticecodex:mana_slash` | 已手动接入，见 [末影首批](apprentice-ender.md)；双版本构建／静态检查通过，运行待验证 |
| 阔步前行 | `apprenticecodex:long_stride` | 已手动接入，见 [末影移动与储物](apprentice-ender-support.md)；原生玩家能力，双版本构建／静态检查通过，运行待验证 |
| 裂隙通道 | `apprenticecodex:rift_hole` | 已手动接入，见 [末影收尾](apprentice-ender-final.md)；双版本构建／静态检查通过，运行待验证 |
| 造物者之翼 | `apprenticecodex:demicreator_wings` | 已手动接入，见 [末影收尾](apprentice-ender-final.md)；双版本构建／静态检查通过，运行待验证 |
| 幻影回避 | `apprenticecodex:mirage_avoidance` | 已手动接入，见 [末影移动与储物](apprentice-ender-support.md)；原生玩家能力，双版本构建／静态检查通过，运行待验证 |
| 锚点闪现 | `apprenticecodex:anchor_blink` | 已手动接入，见 [末影收尾](apprentice-ender-final.md)；双版本构建／静态检查通过，运行待验证 |
| 侍从凝视 | `apprenticecodex:servant_gaze` | 已手动接入，见 [末影收尾](apprentice-ender-final.md)；双版本构建／静态检查通过，运行待验证 |
| 摇曳之星 | `apprenticecodex:wavering_star` | 已手动接入，见 [末影首批](apprentice-ender.md)；双版本构建／静态检查通过，运行待验证 |
| 迅捷闪现 | `apprenticecodex:quick_blink` | 已手动接入，见 [末影收尾](apprentice-ender-final.md)；双版本构建／静态检查通过，运行待验证 |

### evocation

| 法术 | ID | 状态 |
| --- | --- | --- |
| 多重魔弓 | `apprenticecodex:archer_multiple` | 已手动接入，见 [唤魔首批](apprentice-evocation.md)；双版本构建／静态检查通过，运行待验证 |
| 羽刃风暴 | `apprenticecodex:feather_rush` | 已手动接入，见 [唤魔首批](apprentice-evocation.md)；双版本构建／静态检查通过，运行待验证 |
| 斩击之刃 | `apprenticecodex:slash_blade` | 已手动接入，见 [唤魔首批](apprentice-evocation.md)；双版本构建／静态检查通过，运行待验证 |
| 精准利刃 | `apprenticecodex:precision_jack` | 已手动接入，见 [唤魔首批](apprentice-evocation.md)；双版本构建／静态检查通过，运行待验证 |
| 自动炮塔 | `apprenticecodex:auto_turret` | 已手动接入，见 [适配记录](apprentice-evocation-tools.md)；运行验证边界见该记录 |
| 随行宝箱 | `apprenticecodex:companion_trunk` | 已手动接入，见 [适配记录](apprentice-evocation-tools.md)；运行验证边界见该记录 |
| 搜寻信标 | `apprenticecodex:search_beacon` | 已手动接入，见 [适配记录](apprentice-evocation-utility.md)；运行验证边界见该记录 |
| 驯兽口袋 | `apprenticecodex:tamers_pocket` | 已手动接入，见 [适配记录](apprentice-evocation-utility.md)；运行验证边界见该记录 |
| 静默刺客 | `apprenticecodex:silent_assassin` | 已手动接入，见 [适配记录](apprentice-evocation-weapons.md)；运行验证边界见该记录 |
| 齐射火铳 | `apprenticecodex:tiro_volley` | 已手动接入，见 [适配记录](apprentice-evocation-utility.md)；运行验证边界见该记录 |
| 召唤单手剑 | `apprenticecodex:bound_sword` | 已手动接入，见 [适配记录](apprentice-evocation-tools.md)；运行验证边界见该记录 |
| 召唤战弓 | `apprenticecodex:bound_bow` | 已手动接入，见 [适配记录](apprentice-evocation-tools.md)；运行验证边界见该记录 |
| 致命突袭 | `apprenticecodex:lethal_assault` | 已手动接入，见 [适配记录](apprentice-evocation-weapons.md)；运行验证边界见该记录 |
| 刃舞者 | `apprenticecodex:edge_dancer` | 已手动接入，见 [唤魔装备收尾](apprentice-evocation-final.md)；运行待验证 |
| 线性建造 | `apprenticecodex:linear_build` | 已手动接入，见 [唤魔装备收尾](apprentice-evocation-final.md)；运行待验证 |
| 风神 | `apprenticecodex:fujin` | 已手动接入，见 [适配记录](apprentice-evocation-weapons.md)；运行验证边界见该记录 |
| 呼唤扫帚 | `apprenticecodex:call_broom` | 已手动接入，见 [唤魔装备收尾](apprentice-evocation-final.md)；运行待验证 |

### eldritch

| 法术 | ID | 状态 |
| --- | --- | --- |
| 色彩转换 | `apprenticecodex:palette_shift` | 原生法杖接收／改色辅助；见 [邪术收尾](apprentice-eldritch-final.md) |
| 月光斩 | `apprenticecodex:moon_light` | 完整近身拔刀＋空间斩／反制，自身／友军／位置；见 [适配记录](apprentice-moon-transcription.md) |
| 深渊感知 | `apprenticecodex:deep_sensor` | 原生振动感知，自身／友方玩家；见 [邪术首批](apprentice-eldritch.md) |
| 幽影之翼 | `apprenticecodex:spectral_wing` | 原生滑翔／加速，自身／友方玩家；见 [邪术首批](apprentice-eldritch.md) |
| 回响施法 | `apprenticecodex:echo_cast` | 原生回响法杖层数与后续重放；见 [邪术收尾](apprentice-eldritch-final.md) |
| 异界透镜 | `apprenticecodex:otherworld_lens` | 临时原生窗口、持续耗蓝与客户端显示；见 [邪术收尾](apprentice-eldritch-final.md) |
| 魔力转写 | `apprenticecodex:mana_transcription` | 自身／友方玩家，原生附魔提取与铁砧惩罚重置；见 [适配记录](apprentice-moon-transcription.md) |
| 回响之箭 | `apprenticecodex:echo_arrow` | 完整首箭＋延迟箭雨替换；见 [邪术首批](apprentice-eldritch.md) |
| 灵魂转化 | `apprenticecodex:soul_conversion` | Malum 原生法杖恢复，保留可选依赖／装备条件；见 [邪术收尾](apprentice-eldritch-final.md) |

## 鲜血系核对要点

- 鲜血之箭：保留原生伤害配置、等级、延迟重力（普通飞行）、尾迹、命中后宝珠、击杀宝珠翻倍和宝珠所有权；Ars 特殊载体只有一个运动驱动者，命中调用完整原生回调，成功伤害才续接。
- 迷雾形态：原生 onCast 接受 LivingEntity，但缓降/水面支撑/雾粒子依赖 PlayerTick，渲染也有玩家限定；只添加状态不能宣称已经支持非玩家完整执行。攻击移除状态由原生 LivingDamage 事件负责。
- 血之烙印：实际是苦无弹体，有直击和后续爆发，必须一起保留；不能根据名称误判为单纯状态魔符。
- 彼岸之花：使用召唤武器生命周期，需要核对生成、持有、释放与清理，而不是只调用 onCast。

## 验证记录

- Neo 首次 compileJava/processResources 通过。
- 第一次定向 GameTest 未运行到测试阶段：隔离 libs 中 Iron’s Lib 2.1.0 / GeckoLib 4.9.2 不满足学徒法典 1.0.1。Gradle 返回成功不能作为通过依据。已仅将隔离工作树依赖更新为实例已有的 Iron’s Lib 2.3.0 / GeckoLib 4.9.3，重新执行。
- 补齐独立测试命名空间的 empty 结构后，Neo 三项 GameTest 全部实际执行并通过：手动注册/配方/AI 提示，正常弹射物命中伤害与一次续接及原生治疗宝珠生成，60 tick 环绕轨迹跟随。
- Forge compileJava/processResources 通过；直接 javap 核对发行包 tick/onHitEntity/onHitBlock/defineSynchedData 的 SRG 名，均与双名选择器一致。仍需 Forge 运行及最终重混淆包检查，编译不代替它们。
- 待补：伤害取消不续接、击杀宝珠数量、费用失败/创造、可选依赖缺席、客户端尾迹/宝珠画面。当前已接入鲜血之箭、血之烙印、彼岸之花，不将整组鲜血系或全目标记为完成；未部署/发布。

### 血之烙印增量

- 原生苦无、200 tick 烙印、死亡爆发、吸血及彼岸之花加成全部交给原模组；不复制爆炸/治疗实现。原生不对玩家挂印和爆发伤害的限制保留。
- 给原生 BloodBrandState 记录 Conflux 上下文和流派；状态 save/load 保存联动标记及权重。不会将受害者标记为施法者，也不会改变未通过本联动施加的原生烙印。
- Neo 四项实际通过（新增一项覆盖挂印、死亡爆发、吸血和状态保存恢复）。测试最初误将牛设为 10 生命（满血），导致治疗断言失败；改成 5 生命后验证通过，未因此修改原生治疗逻辑。
- 之后补齐不同 damageOwner 的 UUID 同步；Forge 主代码与测试编译通过。该细分归属情况尚未单独运行验证。
- 血之烙印现支持等级增减、弹速、分裂；爆发范围和标记持续时间仍为原生值。尚未添加对应的扩散/时效增强，不假装它们已生效。
- Neo 证据：build/apprentice-blood-test.log；Forge 编译：build/apprentice-brand-forge-compile.log。客户端外观和 Forge 实际运行仍待本组收拢验证。

### 彼岸之花增量

- 使用原生 HiganbanaKatanaEntity，调用原生初始化与完成回调，保留四连斩、动画/拖尾、原生吸血事件和血之烙印的增强爆发。Higanbana 的原生行为是原地攻击，不会持续跟随施法者；适配同样不跟随。
- 接受自身/友军执行和方块位置。实体使用头部朝向，在眼部下方 0.75 格、向前最多 0.9 格的原生偏移；保留碰撞约束。方块以实际命中点为中心、入射方向决定朝向。攻击盒仍遵循原生水平斩击，不伪造垂直攻击盒。
- 原施法者保留伤害与吸血归属。敌对实体不是合法增益执行者，失败不扣费。扩散可选择额外友军，各自生成一把刀；不改变原生四次斩击数或范围。
- EffectResources 接纳显式手动适配的 Apprentice 原生载荷，负责所有者失效、权限和最长存活期清理；本能力一次付费。未安装学徒法典时不注册空壳。
- Neo 五项测试实际通过，其中新增验证友军头部朝向、敌方执行失败不扣费、原地停留、四连斩初值、原生伤害/吸血和自然清理。Forge 主代码及测试代码编译通过。方块执行与客户端画面尚未人工验证。
- 实例未部署，CF 未发布，版本号未递增。本分支为学校批次开发中的检查点。

## Blood completion checkpoint (2026-11-05)

All four Blood entries now have manual adapters and Instinct hints. Mist Form uses native duration/power, attributes, jump bonus, vulnerability and attack cancellation. Native player events remain unchanged; non-player recipients additionally use the same falling/fluid rules and passable-block tags/config. Non-player rendering is hidden while the native effect exists, without persisting an invisibility flag. Position-only and hostile targets fail without charge. Existing generic native-scroll recipe/icon paths remain in use.

Validation: NeoForge six Blood GameTests passed (including mist ally/hostile payment, slow fall, water stance, sneaking and native attack cancellation); optional-dependency-absent smoke passed. Forge compile/test compile/reobfuscated JAR passed and Mist fluid hook maps to `m_203441_` in the packaged refmap. Forge runtime could not reach tests: the pinned Core's `ProjectileGlyphTypeMixin` expects `AbstractAugment.getTypeName`, missing in the isolated Ars 4.12.7 environment. Core was not modified. This is not a Forge runtime pass.

Remaining verification: client visual/manual checks (particularly non-player mist visibility and collision), broader projectile cancellation/NEG combinations. No shared instance deployment or publication. The NPC movement adaptation retains upstream MIT attribution in THIRD_PARTY_NOTICES.md.
