"""Verify native entrypoints and final packaging; does not replace a Minecraft runtime test."""
import argparse
import json
import subprocess
import zipfile
from pathlib import Path

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--platform', choices=['forge', 'neoforge'], required=True)
parser.add_argument('--artifact', type=Path, required=True)
parser.add_argument('--javap', required=True)
args = parser.parse_args()
root = Path(__file__).resolve().parent.parent
native = root / ('forge/libs/apprentice-codex-forge1201.jar' if args.platform == 'forge' else 'libs/apprentice-codex.jar')
def code(name):
    return subprocess.run([args.javap, '-p', '-c', '-s', '-classpath', str(native),
                           'jp.aquafactory.apprenticecodex.' + name],
                          check=True, capture_output=True, text=True, encoding='utf8').stdout

divine = code('spell.divinepossession.DivinePossession')
assert 'getDurationTicks(int, net.minecraft.world.entity.LivingEntity)' in divine
assert '(ILnet/minecraft/world/entity/LivingEntity;)I' in divine
idol = code('spell.idolreconstruction.IdolReconstruction')
for method in ['getEffectiveCastTime(', 'checkPreCastConditions(', 'onCast(']:
    assert method in idol, method
assert 'UndyingEmblemRuntime.advanceCooldown:' in idol
runtime = code('item.curios.undyingemblem.UndyingEmblemRuntime')
for method in ['isEquipped(', 'isOnCooldown(', 'getRemainingCooldownTicks(']:
    assert method in runtime, method
with zipfile.ZipFile(native) as z:
    lang = json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
    assert lang['spell.apprenticecodex.divine_possession'] == '神降临'
    assert lang['spell.apprenticecodex.idol_reconstruction'] == '偶像修复'
    for item in ['element_maiden_robe_robe', 'undying_emblem']:
        assert 'item.apprenticecodex.' + item in lang
    for spell in ['divine_possession', 'idol_reconstruction']:
        assert 'assets/apprenticecodex/textures/gui/spell_icons/' + spell + '.png' in z.namelist()
with zipfile.ZipFile(args.artifact) as z:
    assert z.testzip() is None
    files = set(z.namelist())
    config = json.loads(z.read('irons_nouveau.mixins.json'))
    assert config['mixins'].count('ApprenticeDivineAccess') == 1
    for mixin in config['mixins'] + config.get('client', []):
        assert (config['package'] + '.' + mixin).replace('.', '/') + '.class' in files
    if config.get('refmap'):
        assert config['refmap'] in files
    hook = z.read('dev/ironsnouveau/mixin/ApprenticeDivineAccess.class')
    assert b'getDurationTicks' in hook
    resources = z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
    for item in ['element_maiden_robe_robe', 'undying_emblem']:
        assert ('apprenticecodex:' + item).encode() in resources
    for spell in ['divine_possession', 'idol_reconstruction']:
        for locale in ['zh_cn', 'en_us']:
            lang = json.loads(z.read('assets/irons_nouveau/lang/' + locale + '.json'))
            assert lang['irons_nouveau.apprentice.' + spell]
        assert json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + spell + '.json'))['tags']
    for path in ['pack.mcmeta', 'LICENSE', 'THIRD_PARTY_NOTICES.md']:
        assert path in files
    assert not any(p.startswith(('jp/aquafactory/', 'assets/apprenticecodex/', 'libs/')) or 'HolyFinalGameTests' in p for p in files)
print(json.dumps({'platform': args.platform, 'nativeAndPackage': 'PASS', 'runtime': 'NOT RUN'}))
