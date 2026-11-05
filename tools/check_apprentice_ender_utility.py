"""Check the actual native targets and packaged resources for the Ender utility batch."""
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

def code(name, jar=native):
    return subprocess.run([a.javap, '-p', '-c', '-s', '-classpath', str(jar), name], check=True,
                          capture_output=True, text=True, encoding='utf8').stdout

def upstream(name):
    return code('jp.aquafactory.apprenticecodex.' + name)

remote = upstream('spell.remoteeye.RemoteEye')
assert 'private int getDuration(int, net.minecraft.world.entity.LivingEntity)' in remote
assert 'isRemoteEyeDimensionAllowed' in remote
assert 'syncToClient(net.minecraft.server.level.ServerPlayer, jp.aquafactory.apprenticecodex.capability.codexspelldata.spellstates.RemoteEyeState)' in upstream('spell.remoteeye.RemoteEyeSync')
assert 'anchorX' in upstream('spell.remoteeye.RemoteEyeBodyControlEvent')
magnet = upstream('spell.automagnet.AutoMagnetFamiliarEntity')
assert 'private double collectMana;' in magnet
assert 'private boolean tryConsumeCollectMana(net.minecraft.world.entity.LivingEntity)' in magnet
assert 'tryConsumeCollectMana:' in magnet and 'ExperienceOrb' in magnet
manager = upstream('spell.automagnet.AutoMagnetFamiliarManager')
assert '(Lnet/minecraft/server/level/ServerPlayer;DDLjp/aquafactory/apprenticecodex/spell/automagnet/AutoMagnetCollectionMode;)V' in manager
assert 'public static void deactivate(net.minecraft.server.level.ServerPlayer)' in manager
assert 'public static void removeOnlyEntity(net.minecraft.server.level.ServerPlayer)' in manager
assert 'MANIFESTATION_GRIMOIRE' in upstream('item.magicitem.GrimoireManifest')
assert 'ItemRegistry.ENDER_GRIMOIRE' in upstream('spell.manifestationgrimoire.ManifestationGrimoire')

names = {'remote_eye':'远程之眼', 'manifestation_grimoire':'魔导书显形', 'auto_magnet':'自动磁石'}
with zipfile.ZipFile(native) as z:
    lang = json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
    for spell, name in names.items():
        assert lang['spell.apprenticecodex.' + spell] == name, (spell, lang['spell.apprenticecodex.' + spell])
        assert 'assets/apprenticecodex/textures/gui/spell_icons/' + spell + '.png' in z.namelist()
    assert lang['item.apprenticecodex.grimoire_manifest'] == '魔导书名录'

with zipfile.ZipFile(a.artifact) as z:
    assert z.testzip() is None
    files = set(z.namelist())
    cfg = json.loads(z.read('irons_nouveau.mixins.json'))
    for mixin in cfg['mixins'] + cfg.get('client', []):
        assert (cfg['package'] + '.' + mixin).replace('.', '/') + '.class' in files
    if cfg.get('refmap'):
        assert cfg['refmap'] in files
    for mixin, selector in [('ApprenticeRemoteEyeAccess',b'getDuration'),
                            ('ApprenticeAutoMagnetBillingMixin',b'tryConsumeCollectMana'),
                            ('ApprenticeAutoMagnetLifecycleMixin',b'activate(Lnet/minecraft/server/level/ServerPlayer;DDLjp/aquafactory/apprenticecodex/spell/automagnet/AutoMagnetCollectionMode;)V')]:
        assert mixin in cfg['mixins']
        contents = z.read('dev/ironsnouveau/mixin/' + mixin + '.class')
        assert selector in contents and b'org/spongepowered/asm/mixin/Pseudo' in contents
    for cls in ['RemoteEyeAdapter', 'ManifestGrimoireAdapter', 'AutoMagnetAdapter', 'AutoMagnetBilling']:
        assert 'dev/ironsnouveau/compat/apprentice/' + cls + '.class' in files
    assert b'apprenticecodex:grimoire_manifest' in z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
    for spell in names:
        for locale in ['zh_cn', 'en_us']:
            lang = json.loads(z.read('assets/irons_nouveau/lang/' + locale + '.json'))
            assert lang['irons_nouveau.apprentice.' + spell]
        hints = json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + spell + '.json'))
        assert 'ars_conflux:utility' in hints['tags']
        if spell != 'manifestation_grimoire':
            assert 'ars_conflux:player_only' in hints['tags']
    for path in ['pack.mcmeta', 'LICENSE', 'THIRD_PARTY_NOTICES.md']:
        assert path in files
    assert b'remote-eye state initialization' in z.read('THIRD_PARTY_NOTICES.md')
    assert not any(n.startswith(('jp/aquafactory/', 'assets/apprenticecodex/', 'data/apprenticecodex/', 'libs/'))
                   or 'EnderUtilityGameTests' in n for n in files)
print(json.dumps({'platform':a.platform, 'nativeSignaturesAndResources':'PASS', 'runtime':'NOT RUN'}))
