"""Verify gun hooks against actual native releases and the final addon archive."""
import argparse
import json
import re
import subprocess
import zipfile
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--platform', choices=['forge', 'neoforge'], required=True)
    parser.add_argument('--artifact', type=Path, required=True)
    parser.add_argument('--javap', default='javap')
    args = parser.parse_args()
    root = Path(__file__).resolve().parent.parent
    native = root / ('forge/libs/apprentice-codex-forge1201.jar' if args.platform == 'forge' else 'libs/apprentice-codex.jar')
    base = 'jp.aquafactory.apprenticecodex.'
    guns = {
        'quickarms.QuickArmsHandgunEntity': ['fire', 'setFireStandby'],
        'commencefire.CommenceFireRifleEntity': ['getAimingPosition', 'damageTarget', 'fire', 'setCastingReticleEffect'],
        'breachingenemy.BreachingEnemyShotgunEntity': ['prepareForFire', 'fire'],
        'bulletstream.BulletStreamMinigunEntity': ['setSpellLevel', 'releaseWeapon'],
        'dualacrobat.DualAcrobatSmgEntity': ['calculateCenterPosition', 'updateFormation'],
        'flyswatter.FlySwatterLauncherEntity': ['getAimingPosition', 'startFiring', 'addLockOnTarget'],
    }
    classes = {'spell.' + k: v + ['tickOnServer', 'getStandbyPosition'] for k, v in guns.items()}
    classes.update({
        'utility.RaycastTools': ['raycast', 'raycastFromEyeWithAimAssist'],
        'spell.fieldoverseer.FieldOverseerStaffEntity': ['tickServer', 'transferOwnerMana', 'spawnManaTransferParticles'],
        'spell.fieldoverseer.FieldOverseerManager': ['validate'],
    })
    for package, name in [('quickarms', 'QuickArms'), ('commencefire', 'CommenceFire'),
                          ('breachingenemy', 'BreachingEnemy'), ('bulletstream', 'BulletStream'),
                          ('dualacrobat', 'DualAcrobat'), ('flyswatter', 'FlySwatter')]:
        classes['spell.' + package + '.' + name] = ['getDamage']
    output = {}
    for cls, methods in classes.items():
        code = subprocess.run([args.javap, '-p', '-s', '-c', '-classpath', str(native), base + cls],
                              check=True, capture_output=True, text=True, encoding='utf8').stdout
        output[cls] = code
        for method in methods:
            assert re.search(r'\b' + re.escape(method) + r'\(', code), (cls, method)
    yaw = 'm_146908_' if args.platform == 'forge' else 'getYRot'
    pitch = 'm_146909_' if args.platform == 'forge' else 'getXRot'
    for cls in ['commencefire.CommenceFireRifleEntity', 'dualacrobat.DualAcrobatSmgEntity', 'flyswatter.FlySwatterLauncherEntity']:
        assert 'net/minecraft/world/entity/LivingEntity.' + yaw + ':()F' in output['spell.' + cls], cls
    assert 'net/minecraft/world/entity/LivingEntity.' + pitch + ':()F' in output['spell.flyswatter.FlySwatterLauncherEntity']
    with zipfile.ZipFile(args.artifact) as jar:
        assert jar.testzip() is None
        entries = set(jar.namelist())
        config = json.loads(jar.read('irons_nouveau.mixins.json'))
        if config.get('refmap'):
            assert config['refmap'] in entries
        for cls in config['mixins'] + config.get('client', []):
            assert (config['package'] + '.' + cls).replace('.', '/') + '.class' in entries, cls
        for cls, selector in [('ApprenticeGunYawMixin', yaw), ('ApprenticeFlyPitchMixin', pitch)]:
            assert selector.encode() in jar.read('dev/ironsnouveau/mixin/' + cls + '.class'), (cls, selector)
        for required in ['LICENSE', 'THIRD_PARTY_NOTICES.md', 'pack.mcmeta']:
            assert required in entries, required
        for name in ['quick_arms', 'commence_fire', 'quick_arms_shot', 'commence_fire_shot',
                     'breaching_enemy', 'bullet_stream', 'dual_acrobat', 'fly_swatter', 'field_overseer']:
            path = 'data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + name + '.json'
            assert json.loads(jar.read(path))['tags'], path
        for locale in ['en_us', 'zh_cn']:
            lang = json.loads(jar.read('assets/irons_nouveau/lang/' + locale + '.json'))
            for name in ['quick_arms', 'commence_fire']:
                assert lang['irons_nouveau.apprentice.' + name + '.shot.name']
        assert not any(n.startswith(('jp/aquafactory/', 'assets/apprenticecodex/', 'data/apprenticecodex/', 'libs/')) for n in entries)
        assert not any('ApprenticeGunCases' in n or 'ApprenticeGunGameTests' in n for n in entries)
    print(json.dumps({'platform': args.platform, 'nativeGunSelectors': 'PASS',
                      'productionRotationInvocations': 'PASS', 'finalMixinClassesAndRefmap': 'PASS',
                      'metadataAndNineGlyphHints': 'PASS', 'noUpstreamContent': 'PASS'}))


if __name__ == '__main__':
    main()
