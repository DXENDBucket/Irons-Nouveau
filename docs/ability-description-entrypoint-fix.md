# Boss／物品能力描述入口修复

灰烬源质图标对应追踪焰刃。六种能力的中英文描述均已存在，但 AbilityGlyph / AbilityProjectile 仅覆盖 getBookDescription，没有覆盖法术书读取的 Component 入口 getBookDescLang，因而可能显示原生推导的缺失键。

两个入口现在使用同一条已有翻译。没有修改法术数值或素材。两平台构建和Forge重混淆通过；最终包检查六种能力的中英文描述与两个类的Component入口。未启动游戏。

已替换万法归一的0.17.45开发包，复制前无运行中的Minecraft，复制后字节一致。未上传Iron到CF；Conflux发布独立处理。

Neo SHA-256: `c0a82c9b29e56c9fbfb1ebc91786f18d96b2ade2ba65d532162b9f1b19503b26`
