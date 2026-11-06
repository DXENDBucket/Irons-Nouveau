"""Check the installed native APIs and both final distribution JARs for the first eldritch batch."""
import argparse
import json
import subprocess
import zipfile
from pathlib import Path

p = argparse.ArgumentParser()
p.add_argument('--platform', choices=['forge', 'neoforge'], required=True)
p.add_argument('--artifact', type=Path, required=True)
p.add_argument('--javap', required=True)
a = p.parse_args()
root = Path(__file__).resolve().parent.parent
forge = a.platform == 'forge'
native = root / ('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar')

def code(cls):
    return subprocess.run([a.javap, '-p', '-c', '-s', '-classpath', str(native),
                           'jp.aquafactory.apprenticecodex.' + cls], check=True, capture_output=True,
                          text=True, encoding='utf8').stdout

assert 'getDuration(int, net.minecraft.world.entity.LivingEntity)' in code('spell.deepsensor.DeepSensor')
wing = code('spell.spectralwing.SpectralWing')
for token in ['checkPreCastConditions', 'hasWingConflict', 'SPECTRAL_WING_STATE', 'applyBoost', 'activateWing']:
    assert token in wing, token
assert 'getArrowCount(int, net.minecraft.world.entity.LivingEntity)' in code('spell.echoarrow.EchoArrow')
assert 'getDamage()' in code('spell.echoarrow.EchoArrow')
arrow = code('spell.echoarrow.EchoArrowEntity')
core = code('spell.echoarrow.EchoArrowCoreEntity')
for token in (['m_8119_', 'm_5790_', 'm_8060_', 'm_5603_'] if forge else ['tick()', 'onHitEntity', 'onHitBlock', 'canHitEntity']):
    assert token in arrow, token
for token in ['configure', 'acceptImpact', 'fireArrow', 'nextShot', 'onAntiMagic']:
    assert token in core, token
assert ('ServerLevel.m_7967_' if forge else 'ServerLevel.addFreshEntity') in core

mixins = ['ApprenticeDeepSensorAccess', 'ApprenticeEchoArrowAccess', 'ApprenticeEchoArrowMixin', 'ApprenticeEchoCoreMixin']
with zipfile.ZipFile(a.artifact) as z, zipfile.ZipFile(native) as upstream:
    assert z.testzip() is None
    names = set(z.namelist())
    config = json.loads(z.read('irons_nouveau.mixins.json'))
    for name in mixins:
        assert name in config['mixins']
        assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/' + name + '.class')
    for name in config['mixins'] + config.get('client', []):
        assert (config['package'] + '.' + name).replace('.', '/') + '.class' in names
    if forge:
        maps = json.loads(z.read(config['refmap']))['mappings']['dev/ironsnouveau/mixin/ApprenticeEchoCoreMixin']
        assert any('addFreshEntity' in key and 'm_7967_' in value for key, value in maps.items()), maps
    for locale in ['zh_cn', 'en_us']:
        lang = json.loads(z.read('assets/irons_nouveau/lang/' + locale + '.json'))
        native_lang = json.loads(upstream.read('assets/apprenticecodex/lang/' + locale + '.json'))
        for spell in ['deep_sensor', 'spectral_wing', 'echo_arrow']:
            assert lang['irons_nouveau.apprentice.' + spell]
            assert native_lang['spell.apprenticecodex.' + spell]
            assert json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + spell + '.json'))['tags']
    for name in ['LICENSE', 'THIRD_PARTY_NOTICES.md', 'pack.mcmeta']:
        assert name in names
    assert not any(name.startswith(('jp/aquafactory/', 'assets/apprenticecodex/', 'data/apprenticecodex/', 'libs/'))
                   or 'ApprenticeEldritchGameTests' in name for name in names)
print(json.dumps({'platform': a.platform, 'nativeAPI_mapping_resources': 'PASS'}))
