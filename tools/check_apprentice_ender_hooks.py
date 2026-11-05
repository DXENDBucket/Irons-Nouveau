"""Audit actual native method descriptors and packaged hooks; not a runtime test."""
import argparse
import json
import re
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
                           'jp.aquafactory.apprenticecodex.' + name],
                          check=True, capture_output=True, text=True, encoding='utf8').stdout

blast = code('spell.arcaneblast.ArcaneBlast')
# Match every invocation selector against the actual onCast bytecode, not just a declaration.
hook = (root / 'common/src/main/java/dev/ironsnouveau/mixin/ApprenticeArcaneBlastMixin.java').read_text()
for owner, method, descriptor in re.findall(r'target="L([^;]+);([^\(]+)(\([^\"]+)"', hook):
    assert owner + '.' + method + ':' + descriptor in blast, (method, descriptor)
beam = code('spell.arcanebeam.ArcaneBeam')
for name in ['getDamage', 'getChargeDamageAmplifier']:
    assert name + '(int, net.minecraft.world.entity.LivingEntity)' in beam, name
slash_spell = code('spell.manaslash.ManaSlash')
for signature in ['resolveCatalystStack(net.minecraft.world.entity.LivingEntity)',
                  'getDamage(int, net.minecraft.world.entity.LivingEntity, net.minecraft.world.item.ItemStack)',
                  'getDamageMultiplier()']:
    assert signature in slash_spell, signature
slash = code('spell.manaslash.ManaSlashProjectileEntity')
beam_entity = code('spell.arcanebeam.ArcaneBeamEntity')
tick = 'm_8119_' if a.platform == 'forge' else 'tick'
block = 'm_8060_' if a.platform == 'forge' else 'onHitBlock'
assert 'void ' + tick + '();' in slash
assert 'void ' + tick + '();' in beam_entity
assert 'void ' + block + '(net.minecraft.world.phys.BlockHitResult);' in slash
for text in ['java.util.Set<java.lang.Integer> victimIds;', 'float getRadius();',
             'void setRadius(float);', 'void damageEntity(net.minecraft.world.entity.Entity);']:
    assert text in slash, text
mantle = code('item.curios.shootingstarmantle.ShootingStarMantleRuntime')
assert 'boolean toggle(net.minecraft.server.level.ServerPlayer)' in mantle

names = {'arcane_blast': '奥术爆轰', 'arcane_beam': '奥术光束',
         'mana_slash': '魔力斩击', 'wavering_star': '摇曳之星'}
with zipfile.ZipFile(native) as z:
    lang = json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
    for spell, name in names.items():
        assert lang['spell.apprenticecodex.' + spell] == name
        assert 'assets/apprenticecodex/textures/gui/spell_icons/' + spell + '.png' in z.namelist()
    for item in ['crystal_bladed_staff', 'shooting_star_mantle']:
        assert 'item.apprenticecodex.' + item in lang

with zipfile.ZipFile(a.artifact) as z:
    assert z.testzip() is None
    files = set(z.namelist())
    cfg = json.loads(z.read('irons_nouveau.mixins.json'))
    for mixin in ['ApprenticeArcaneBlastMixin', 'ApprenticeArcaneBeamAccess',
                  'ApprenticeArcaneBeamTickMixin', 'ApprenticeManaSlashAccess', 'ApprenticeManaSlashMixin']:
        assert cfg['mixins'].count(mixin) == 1, mixin
    for mixin in cfg['mixins'] + cfg.get('client', []):
        assert (cfg['package'] + '.' + mixin).replace('.', '/') + '.class' in files
    if cfg.get('refmap'):
        assert cfg['refmap'] in files
    for cls in ['ApprenticeArcaneBeamTickMixin', 'ApprenticeManaSlashMixin']:
        assert tick.encode() in z.read('dev/ironsnouveau/mixin/' + cls + '.class')
    assert block.encode() in z.read('dev/ironsnouveau/mixin/ApprenticeManaSlashMixin.class')
    resources = z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
    for item in ['crystal_bladed_staff', 'shooting_star_mantle']:
        assert ('apprenticecodex:' + item).encode() in resources
    for spell in [*names, 'mana_slash_projectile']:
        assert json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + spell + '.json'))['tags']
    for locale in ['zh_cn', 'en_us']:
        lang = json.loads(z.read('assets/irons_nouveau/lang/' + locale + '.json'))
        for spell in names:
            assert lang['irons_nouveau.apprentice.' + spell]
        for suffix in ['name', 'description']:
            assert lang['irons_nouveau.apprentice.mana_slash.projectile.' + suffix]
    for path in ['pack.mcmeta', 'LICENSE', 'THIRD_PARTY_NOTICES.md']:
        assert path in files
    assert not any(n.startswith(('jp/aquafactory/', 'assets/apprenticecodex/', 'data/apprenticecodex/', 'libs/'))
                   or 'ApprenticeEnderGameTests' in n for n in files)
print(json.dumps({'platform': a.platform, 'nativeHooksAndPackage': 'PASS', 'runtime': 'NOT RUN'}))
