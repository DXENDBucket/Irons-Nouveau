"""Check native hook descriptors, final resources and Forge mappings for the nature utilities."""
import argparse
import json
from pathlib import Path
import subprocess
import zipfile

p = argparse.ArgumentParser()
p.add_argument('--platform', choices=['forge', 'neoforge'], required=True)
p.add_argument('--artifact', type=Path, required=True)
p.add_argument('--javap', required=True)
a = p.parse_args()
root = Path(__file__).resolve().parent.parent
forge = a.platform == 'forge'
native = root / ('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar')
cache = {}


def code(cls):
    if cls not in cache:
        cache[cls] = subprocess.run([a.javap, '-p', '-c', '-s', '-classpath', str(native),
                                    'jp.aquafactory.apprenticecodex.' + cls],
                                   check=True, capture_output=True, text=True, encoding='utf8').stdout
    return cache[cls]


earth = code('spell.earthforge.EarthForge')
for token in ['getRange', 'getRadius', 'resolveCenterPos', 'collectPlaceablePositions',
              '(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;I)Ljava/util/List;']:
    assert token in earth, token
job = code('spell.earthforge.EarthForgeJob')
for token in ['private boolean complete;', 'placingPlayer;', 'effectDirection;', 'void tick(', 'void tryPlace(',
              'useItemOnBlockByPlayerMainHand', 'spawnPlaceParticles']:
    assert token in job, token
harvest = code('spell.harvestmoon.HarvestMoon')
for token in ['HarvestMoonTargetCollector.collect', 'HarvestMoonJobManager.submit', 'collectSheep',
              'CraftsmansDelight.isEquippedBy', 'getRange', 'api/spells/AbstractSpell.onCast']:
    assert token in harvest, token
harvest_job = code('spell.harvestmoon.HarvestMoonJob')
for token in ['shearSheep', 'HarvestMoonAction.execute', 'moveNewDropsTo']:
    assert token in harvest_job, token
treasure = code('spell.treasuredivination.TreasureDivination')
for token in ['shouldScanThisTick', 'applyCastingMobility', 'scanNearestTreasure', 'sendScanMessage',
              'LootrTreasureDivinationCompatBridge.shouldIgnoreOpenedTarget',
              'MagicTools.cancelCasting:(Lnet/minecraft/world/entity/LivingEntity;Z)V']:
    assert token in treasure, token
spells = ['earth_forge', 'harvest_moon', 'treasure_divination']
mixins = ['ApprenticeEarthAccess', 'ApprenticeEarthJobMixin', 'ApprenticeHarvestAccess',
          'ApprenticeHarvestMixin', 'ApprenticeTreasureAccess', 'ApprenticeTreasureMixin']
with zipfile.ZipFile(a.artifact) as z:
    assert z.testzip() is None
    names = set(z.namelist())
    config = json.loads(z.read('irons_nouveau.mixins.json'))
    for cls in mixins:
        assert cls in config['mixins']
        assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/' + cls + '.class')
    # INVOKESPECIAL wrappers require the concrete receiver, not AbstractSpell, on both loaders.
    for cls, receiver in [('ApprenticeHarvestMixin', 'harvestmoon/HarvestMoon'), ('ApprenticeLinearMixin', 'linearbuild/LinearBuild')]:
        assert ('Ljp/aquafactory/apprenticecodex/spell/' + receiver + ';Lnet/minecraft/world/level/Level;I').encode() in z.read('dev/ironsnouveau/mixin/' + cls + '.class')
    ticker = z.read('dev/ironsnouveau/mixin/ApprenticeRiftTickerMixin.class')
    if not forge:
        assert b'BlockState;getTicker(Lnet/minecraft/world/level/Level;' in ticker
    if config.get('refmap'):
        assert config['refmap'] in names
        refmap = json.loads(z.read(config['refmap']))
        if forge:
            assert refmap['mappings']
            entry = refmap['mappings']['dev/ironsnouveau/mixin/ApprenticeRiftTickerMixin']
            assert any('BlockState;getTicker' in key and 'm_' in value for key, value in entry.items()), entry
    for spell in spells:
        for locale in ['zh_cn', 'en_us']:
            assert json.loads(z.read('assets/irons_nouveau/lang/' + locale + '.json'))['irons_nouveau.apprentice.' + spell]
        tags = json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + spell + '.json'))['tags']
        assert 'ars_conflux:player_only' in tags and 'ars_conflux:utility' in tags
    for path in ['pack.mcmeta', 'LICENSE', 'THIRD_PARTY_NOTICES.md']:
        assert path in names
    for cls in config['mixins'] + config.get('client', []):
        assert (config['package'] + '.' + cls).replace('.', '/') + '.class' in names
    assert not any(n.startswith(('jp/aquafactory/', 'assets/apprenticecodex/', 'data/apprenticecodex/', 'libs/'))
                   or 'ApprenticeNatureToolsGameTests' in n for n in names)
print(json.dumps({'platform': a.platform, 'nativeHooksAndFinalResources': 'PASS'}))
