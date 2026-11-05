# 神降临与偶像修复

2026-11-06，开发分支 `feature/apprentice-schools`，版本仍为尚未发布的 0.17.45。
固定 Core：`a74ee1c8073a12ee38a7fa3fcf53ef3742232bcb`；未修改其受版本控制文件。
依据两平台 Apprentice Codex 1.0.1 实际发布 JAR。神圣系现为 14/14 手动适配。

## 行为

- 神降临：自身／友军生物效果，受术者必须穿戴原生四件 ElementMaidenRobeItem。
  通过原生私有 duration getter 取得施法者等级／法强决定的时长，再应用延长／缩短时效。
  实际添加原生 DivinePossessionEffect，保留原生学校法强转换、四元素粒子和状态生命周期；不复制状态实现。
  敌人、位置与缺装备目标均失败不付费。默认原生等级 1、费用 600、冷却 300 秒，仍受现有配置与属性影响。
- 偶像修复：自身／友军玩家持续效果，要求佩戴处于恢复中的原生不死徽记。
  原生能力是玩家 capability，未虚构普通生物版本。以实际受术玩家计算预计引导时长。
  启动有一次预付脉冲，后续每 10 tick 付费调用原生 onCast，从原施法账户支付；原生配置决定加速倍率。
  同目标仅保留一个联动修复会话；启动时若已有原生修复吟唱也拒绝。
  每 tick 检查徽记／剩余恢复，修复完成、摘下、死亡、跨维度、权限撤销或资源不足结束。
  detached MagicData 和已有 Conflux channel claim 负责隔离；结束只释放自己的移动限制与登记。
  默认每脉冲原生费用 10、原生冷却 10 秒。持续时长不当作前置吟唱，不能用延长时效直接增加修复速度。

均为效果类，保持已有 glyph_native ID，排在神圣流派；没有额外 AOE。
神降临标 utility/self/ally；偶像修复标 utility/channeling/self/ally/player_only。
名称读取官方本地化，专用描述提供 zh_cn/en_us，图标仅引用原生法术图标。

## 获取

两者原生禁止卷轴合成／掉落，故动态抄写配方使用可实际取得的物品：

- 神降临：元素少女法袍（胸甲）＋魔源宝石，27 XP。
- 偶像修复：不死徽记＋魔源宝石，27 XP。

沿用普通抄写配方，材料会消耗；不创建不可获得卷轴作为唯一配方。

## 验证与边界

- Neo `:jar :sourcesJar :compileGameTestJava` 通过；Forge `:jarJar :reobfJarJar :sourcesJar` 通过。
- `tools/check_apprentice_holy_final.py` 检查两端 native getter/修复入口、官方名称、图标、配方物品、能力提示、Mixin 类、Forge refmap 和许可；均通过。
- 三个 Neo 定向用例已编译：装备门槛／友军受术、缺徽记不付费、装备配方加载。未运行。
- 本批按用户的内存情况未启动游戏或测试服务器。实际持续恢复、客户端粒子／动画、Curios 穿戴和资源耗尽仍待人工／运行时验证。
- 产物哈希见 `apprentice-holy-final-build.json`；未发布 CF，未推送远程。

已部署到万法归一的同名 0.17.45 NeoForge JAR，复制后 SHA256 与构建记录一致；没有替换 Core。
