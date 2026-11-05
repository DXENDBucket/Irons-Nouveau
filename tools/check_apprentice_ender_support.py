"""Check native support spell entrypoints/resources against both actual platform JARs."""
import argparse
import json
import subprocess
import zipfile
from pathlib import Path

p = argparse.ArgumentParser(description=__doc__)
p.add_argument('--platform', choices=['forge', 'neoforge'], required=True)
p.add_argument('--artifact', type=Path, required=True)
p.add_argument('--javap', required=True)
a = p.parse_args()
root = Path(__file__).resolve().parent.parent
native = root / ('forge/libs/apprentice-codex-forge1201.jar' if a.platform == 'forge' else 'libs/apprentice-codex.jar')

def code(name):
    return subprocess.run([a.javap, '-p', '-c', '-s', '-classpath', str(native),
                           'jp.aquafactory.apprenticecodex.' + name], check=True,
                          capture_output=True, text=True, encoding='utf8').stdout

for name in ['assistwings.AssistWings', 'mirageavoidance.MirageAvoidance']:
    text = code('spell.' + name)
    for signature in ['checkPreCastConditions(', 'onCast(']:
        assert signature in text, (name, signature)
    assert 'Capabilities.withSpellData:' in text, name
stride = code('spell.longstride.LongStride')
assert 'onServerCastTick(' in stride and 'EffectRegistry.LONG_STRIDE_MOBILITY' in stride
assert 'getEffectiveCastTime(' in stride
cane = code('item.offhand.ExplorersCane')
assert 'SpellRegistry.LONG_STRIDE' in cane
caps = code('capability.Capabilities')
assert 'getSpellDataOrNull(net.minecraft.world.entity.Entity)' in caps
assert 'boolean tryPlaceBlockByEntity(net.minecraft.world.level.Level, net.minecraft.world.entity.LivingEntity, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.core.Direction)' in code('utility.BlockTools')
shelf = code('spell.personalshelf.PersonalShelfChestBlockEntity')
for signature in ['setShelfData(net.minecraft.world.entity.player.Player, boolean, net.minecraft.core.Direction)',
                  'setLifeRange(double)', 'serverTick(', 'expireAndCloseOpenMenus(']:
    assert signature in shelf, signature
# Native client transmits input even without a native Iron book in hand.
assert 'ClientSpellMovementInputPacket' in code('spell.SpellMovementInputClient')

names = {'assist_wings':'辅助之翼', 'long_stride':'阔步前行',
         'mirage_avoidance':'幻影回避', 'personal_shelf':'私人储物架'}
with zipfile.ZipFile(native) as z:
    lang = json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
    for spell, name in names.items():
        assert lang['spell.apprenticecodex.' + spell] == name
        assert 'assets/apprenticecodex/textures/gui/spell_icons/' + spell + '.png' in z.namelist()
    assert lang['item.apprenticecodex.explorers_cane'] == '探险者手杖'

with zipfile.ZipFile(a.artifact) as z:
    assert z.testzip() is None
    files = set(z.namelist())
    cfg = json.loads(z.read('irons_nouveau.mixins.json'))
    for mixin in cfg['mixins'] + cfg.get('client', []):
        assert (cfg['package'] + '.' + mixin).replace('.', '/') + '.class' in files
    if cfg.get('refmap'):
        assert cfg['refmap'] in files
    for cls in ['EnderPlayerMotionAdapter', 'LongStrideAdapter', 'PersonalShelfAdapter']:
        assert 'dev/ironsnouveau/compat/apprentice/' + cls + '.class' in files
    assert b'apprenticecodex:explorers_cane' in z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
    for spell in names:
        for locale in ['zh_cn','en_us']:
            lang = json.loads(z.read('assets/irons_nouveau/lang/' + locale + '.json'))
            assert lang['irons_nouveau.apprentice.' + spell]
        hints = json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + spell + '.json'))
        assert 'ars_conflux:player_only' in hints['tags']
    for path in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:
        assert path in files
    assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/'))
                   or 'EnderSupportGameTests' in n for n in files)
print(json.dumps({'platform':a.platform,'nativeSignaturesAndResources':'PASS','runtime':'NOT RUN'}))
