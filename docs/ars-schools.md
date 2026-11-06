# Ars 原生学派整理

这是一轮宽松的默认归类，不定义 Conflux 自有流派，也不改变 Iron/Goety 原生学派、伤害类型、费用、冷却、AI 或显示顺序。未来 Ars Unity 可以覆盖这些默认值。

按能力而非 Boss 整组划分；明显兼具两种性质时使用两个学派。不因 Goety 消耗灵魂就把所有法术归入 Anima。多学派的装备收益遵循消费方原有规则，本附属不追加倍率。

注册时同时更新 `part.spellSchools` 和 `school.getSpellParts()`，替换旧归类时移除旧反向成员，避免旧的“召唤”仍参与装备判断。无每 tick 扫描、无客户端专属引用。

Neo/Ars 5 使用本体 `NECROMANCY`（Anima）。Forge/Ars 4 没有此字段，生命／灵魂类回退到操纵；召唤能力仍保留召唤。不会创建与 Elemental 脱节的同名学派或引入硬依赖。原生元素总类通过四个子学派自然覆盖，不重复添加父类。

Iron 表中以原生法术 ID 为键，让效果与弹射物版本保持一致；未列出的已支持法术保持既有归类。其他附属以魔符路径为键。未知第三方法术不通过名称关键词猜测。

自动接入的第三方能力在 common setup（所有注册完成）时读取原生学派／SpellType 一次，不在魔符或物品构造期间提前求取原生法术。已知原生分类对应 Ars 元素、召唤、防护或 Anima；未知分类回退操纵，元数据异常保留默认并记录日志。手动接入的逐能力分类优先。

| 标识 | Ars 学派（Neo） |
| --- | --- |
| `irons_spellbooks:heal` | 生命／灵魂（Anima） |
| `irons_spellbooks:greater_heal` | 生命／灵魂（Anima） |
| `irons_spellbooks:healing_circle` | 生命／灵魂（Anima） |
| `irons_spellbooks:blessing_of_life` | 生命／灵魂（Anima） |
| `irons_spellbooks:cloud_of_regeneration` | 生命／灵魂（Anima） |
| `irons_spellbooks:gluttony` | 生命／灵魂（Anima） |
| `irons_spellbooks:blight` | 生命／灵魂（Anima） |
| `irons_spellbooks:fortify` | 防护 |
| `irons_spellbooks:cleanse` | 防护 |
| `irons_spellbooks:shield` | 防护 |
| `irons_spellbooks:angel_wing` | 防护 |
| `irons_spellbooks:oakskin` | 防护、土 |
| `irons_spellbooks:haste` | 操纵 |
| `irons_spellbooks:slow` | 操纵 |
| `irons_spellbooks:invisibility` | 操纵 |
| `irons_spellbooks:counterspell` | 操纵 |
| `irons_spellbooks:wololo` | 操纵 |
| `irons_spellbooks:echoing_strikes` | 操纵 |
| `irons_spellbooks:blood_step` | 生命／灵魂（Anima）、操纵 |
| `irons_spellbooks:frost_step` | 水、操纵 |
| `irons_spellbooks:summon_vex` | 召唤、生命／灵魂（Anima） |
| `irons_spellbooks:raise_dead` | 召唤、生命／灵魂（Anima） |
| `irons_spellbooks:summon_horse` | 召唤 |
| `irons_spellbooks:summon_swords` | 召唤 |
| `irons_spellbooks:lob_creeper` | 召唤 |
| `irons_spellbooks:chain_creeper` | 召唤 |
| `irons_spellbooks:scapegoat` | 召唤 |
| `irons_spellbooks:spectral_hammer` | 召唤 |
| `irons_spellbooks:summon_polar_bear` | 召唤、水 |
| `irons_spellbooks:root` | 土 |
| `irons_spellbooks:spider_aspect` | 土 |
| `irons_spellbooks:firefly_swarm` | 召唤、土 |
| `irons_spellbooks:sunbeam` | 操纵 |
| `irons_spellbooks:guiding_bolt` | 操纵 |
| `irons_spellbooks:divine_smite` | 操纵 |
| `irons_spellbooks:wisp` | 操纵 |
| `irons_spellbooks:firecracker` | 火 |
| `irons_nouveau:undead_rift` | 召唤、生命／灵魂（Anima） |
| `irons_nouveau:fiery_dagger` | 火 |
| `irons_nouveau:dagger_zone` | 火 |
| `irons_nouveau:ring_of_fire` | 火 |
| `irons_nouveau:ominous_fire_orb` | 火 |
| `irons_nouveau:expulsion` | 气 |
| `apprenticecodex:bloody_arrow` | 生命／灵魂（Anima） |
| `apprenticecodex:blood_brand` | 生命／灵魂（Anima） |
| `apprenticecodex:higanbana` | 生命／灵魂（Anima） |
| `apprenticecodex:mist_form` | 生命／灵魂（Anima）、操纵 |
| `apprenticecodex:frost_rune` | 水 |
| `apprenticecodex:inscribe_ice` | 水 |
| `apprenticecodex:totem_of_permafrost` | 水 |
| `apprenticecodex:lunar_aim` | 水 |
| `apprenticecodex:magic_spear` | 火 |
| `apprenticecodex:artisan_smash` | 火 |
| `apprenticecodex:thermal_process` | 火 |
| `apprenticecodex:thermal_slice` | 火 |
| `apprenticecodex:catch_flame` | 火 |
| `apprenticecodex:combustion_jet` | 火、气 |
| `apprenticecodex:lightning_arrow` | 气 |
| `apprenticecodex:shock` | 气 |
| `apprenticecodex:shiden` | 气 |
| `apprenticecodex:sky_edge` | 气 |
| `apprenticecodex:field_overseer` | 气 |
| `apprenticecodex:quick_arms` | 召唤 |
| `apprenticecodex:commence_fire` | 召唤 |
| `apprenticecodex:breaching_enemy` | 召唤 |
| `apprenticecodex:bullet_stream` | 召唤 |
| `apprenticecodex:dual_acrobat` | 召唤 |
| `apprenticecodex:fly_swatter` | 召唤 |
| `apprenticecodex:sacred_arrow` | 操纵 |
| `apprenticecodex:mage_light` | 操纵 |
| `apprenticecodex:wizardlamp` | 操纵 |
| `apprenticecodex:sense_evil` | 操纵 |
| `apprenticecodex:mana_mending` | 操纵 |
| `apprenticecodex:mana_charge` | 操纵 |
| `apprenticecodex:lock_on_ray` | 操纵 |
| `apprenticecodex:illuminate_stellar` | 操纵 |
| `apprenticecodex:unite_luna` | 操纵 |
| `apprenticecodex:force_field` | 防护 |
| `apprenticecodex:mystic_shield` | 防护 |
| `apprenticecodex:phalanx_charge` | 防护、召唤 |
| `apprenticecodex:divine_possession` | 防护、操纵 |
| `apprenticecodex:idol_reconstruction` | 召唤 |
| `apprenticecodex:arcane_blast` | 操纵 |
| `apprenticecodex:arcane_beam` | 操纵 |
| `apprenticecodex:mana_slash` | 操纵 |
| `apprenticecodex:wavering_star` | 操纵 |
| `apprenticecodex:long_stride` | 操纵 |
| `apprenticecodex:personal_shelf` | 操纵 |
| `apprenticecodex:remote_eye` | 操纵 |
| `apprenticecodex:auto_magnet` | 操纵 |
| `apprenticecodex:mantis_leap` | 操纵 |
| `apprenticecodex:rift_hole` | 操纵 |
| `apprenticecodex:anchor_blink` | 操纵 |
| `apprenticecodex:servant_gaze` | 操纵 |
| `apprenticecodex:quick_blink` | 操纵 |
| `apprenticecodex:assist_wings` | 气、操纵 |
| `apprenticecodex:demicreator_wings` | 气、操纵 |
| `apprenticecodex:mirage_avoidance` | 防护、操纵 |
| `apprenticecodex:manifestation_grimoire` | 召唤、操纵 |
| `apprenticecodex:archer_multiple` | 召唤 |
| `apprenticecodex:feather_rush` | 召唤 |
| `apprenticecodex:slash_blade` | 召唤 |
| `apprenticecodex:precision_jack` | 召唤 |
| `apprenticecodex:auto_turret` | 召唤 |
| `apprenticecodex:companion_trunk` | 召唤 |
| `apprenticecodex:bound_sword` | 召唤 |
| `apprenticecodex:bound_bow` | 召唤 |
| `apprenticecodex:silent_assassin` | 召唤 |
| `apprenticecodex:lethal_assault` | 召唤 |
| `apprenticecodex:tiro_volley` | 召唤 |
| `apprenticecodex:edge_dancer` | 召唤 |
| `apprenticecodex:linear_build` | 召唤 |
| `apprenticecodex:fujin` | 气 |
| `apprenticecodex:search_beacon` | 操纵 |
| `apprenticecodex:tamers_pocket` | 操纵 |
| `apprenticecodex:call_broom` | 召唤、气 |
| `apprenticecodex:healing_bloom` | 土、生命／灵魂（Anima） |
| `apprenticecodex:graced_rain` | 水、生命／灵魂（Anima） |
| `apprenticecodex:heavenly_fist` | 土 |
| `apprenticecodex:terra_resonance` | 土 |
| `apprenticecodex:earth_forge` | 土 |
| `apprenticecodex:harvest_moon` | 土 |
| `apprenticecodex:treasure_divination` | 操纵 |
| `apprenticecodex:tiny_lumberjack` | 召唤、土 |
| `apprenticecodex:world_flatter` | 召唤、土 |
| `apprenticecodex:grind_runner` | 召唤、土 |
| `apprenticecodex:compound_phial` | 操纵 |
| `apprenticecodex:extract` | 操纵 |
| `apprenticecodex:deep_sensor` | 操纵 |
| `apprenticecodex:echo_arrow` | 操纵 |
| `apprenticecodex:moon_light` | 操纵 |
| `apprenticecodex:mana_transcription` | 操纵 |
| `apprenticecodex:palette_shift` | 操纵 |
| `apprenticecodex:echo_cast` | 操纵 |
| `apprenticecodex:otherworld_lens` | 操纵 |
| `apprenticecodex:spectral_wing` | 气、操纵 |
| `apprenticecodex:soul_conversion` | 生命／灵魂（Anima）、操纵 |
