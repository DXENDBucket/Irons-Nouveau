"""Check the holy defense adapters against native releases and final distribution metadata."""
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
    look = 'm_20154_' if args.platform == 'forge' else 'getLookAngle'
    eyes = 'm_146892_' if args.platform == 'forge' else 'getEyePosition'
    collision = 'm_5603_' if args.platform == 'forge' else 'canHitEntity'
    classes = {
        'spell.phalanxcharge.PhalanxCharge': ['onCastNoWeapon', 'onCastTickWithWeapon', 'onCastCompleteWithWeapon', 'getDamage', 'getBaseBeamLength'],
        'spell.phalanxcharge.PhalanxWeaponryEntity': ['tickOnServer', 'startThrustSequence', 'tickThrust', 'applyGuardRotation', 'applyAttackStandbyRotation'],
        'spell.phalanxcharge.PhalanxChargeBeamEntity': ['damageHitTargets'],
        'spell.phalanxcharge.PhalanxStanceGuardEvent': ['createVirtualShield', 'isVirtualShield'],
        'spell.phalanxcharge.PhalanxGuardSuccessFlashEvent': ['onShieldBlock'],
        'spell.phalanxcharge.PhalanxCounterSpellEvent': ['onCounterSpell'],
        'spell.forcefield.ForceFieldDefenseEvent': ['getActiveForceField', 'drainManaOnIntercept', 'neutralizeProjectile', 'interceptNearbyProjectiles'],
        'spell.mysticshield.MysticShieldDefenseEvent': ['spawnShieldEntity', 'releaseStoredDamage', 'getActiveMysticShield', 'interruptByCounterspell'],
        'spell.mysticshield.MysticShieldShieldEntity': ['snapToOwner', 'setOwner', 'm_8097_' if args.platform == 'forge' else 'defineSynchedData'],
        'spell.mysticshield.MysticShieldProjectileEntity': [collision],
    }
    for cls, methods in classes.items():
        code = subprocess.run([args.javap, '-p', '-s', '-classpath', str(native), 'jp.aquafactory.apprenticecodex.' + cls],
                              check=True, capture_output=True, text=True, encoding='utf8').stdout
        for method in methods:
            assert re.search(r'\b' + re.escape(method) + r'\(', code), (cls, method)
    # Verify release-side invocation owners/names used by the platform hooks.
    for cls in ['spell.mysticshield.MysticShieldShieldEntity', 'spell.phalanxcharge.PhalanxWeaponryEntity']:
        code = subprocess.run([args.javap, '-p', '-c', '-classpath', str(native), 'jp.aquafactory.apprenticecodex.' + cls],
                              check=True, capture_output=True, text=True, encoding='utf8').stdout
        if cls.endswith('ShieldEntity'):
            assert 'net/minecraft/world/entity/LivingEntity.' + look + ':()Lnet/minecraft/world/phys/Vec3;' in code
        assert 'net/minecraft/world/entity/LivingEntity.' + ('m_146908_' if args.platform == 'forge' else 'getYRot') + ':()F' in code
    official_names = {'phalanx_charge': '方阵冲锋', 'force_field': '力场护盾', 'mystic_shield': '秘术护盾'}
    with zipfile.ZipFile(native) as z:
        official = json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
        for spell, name in official_names.items():
            assert official['spell.apprenticecodex.' + spell] == name, spell
            assert 'assets/apprenticecodex/textures/gui/spell_icons/' + spell + '.png' in z.namelist(), spell
    with zipfile.ZipFile(args.artifact) as z:
        assert z.testzip() is None
        names = set(z.namelist())
        config = json.loads(z.read('irons_nouveau.mixins.json'))
        if config.get('refmap'):
            assert config['refmap'] in names
        for mixin in config['mixins'] + config.get('client', []):
            assert (config['package'] + '.' + mixin).replace('.', '/') + '.class' in names, mixin
        for mixin, selector in [('ApprenticeDefenseFacingMixin', look), ('ApprenticePhalanxFacingMixin', 'm_146908_' if args.platform == 'forge' else 'getYRot'), ('ApprenticeMysticVisualMixin', 'm_8097_' if args.platform == 'forge' else 'defineSynchedData'), ('ApprenticeDefenseProjectileMixin', collision)]:
            assert selector.encode() in z.read('dev/ironsnouveau/mixin/' + mixin + '.class')
        for resource in ['pack.mcmeta', 'LICENSE', 'THIRD_PARTY_NOTICES.md']:
            assert resource in names
        for spell in official_names:
            assert json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/' + spell + '.json'))['tags']
        for locale in ['en_us', 'zh_cn']:
            language = json.loads(z.read('assets/irons_nouveau/lang/' + locale + '.json'))
            for spell in official_names:
                assert language['irons_nouveau.apprentice.' + spell]
                # The native name key remains owned by Apprentice Codex.
                assert 'spell.apprenticecodex.' + spell not in language
        assert not any(n.startswith(('jp/aquafactory/', 'assets/apprenticecodex/', 'data/apprenticecodex/', 'libs/')) for n in names)
        assert not any('ApprenticeHolyDefenseCases' in n or 'ApprenticeHolyDefenseGameTests' in n or 'HolyTestPlatform' in n for n in names)
    print(json.dumps({'platform': args.platform, 'nativeSelectors': 'PASS', 'officialChineseNames': 'PASS',
                      'finalMixinClassesAndRefmap': 'PASS', 'metadataHintsAndDescriptions': 'PASS',
                      'noUpstreamContent': 'PASS'}))


if __name__ == '__main__':
    main()
