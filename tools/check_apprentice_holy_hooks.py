"""Check the four holy adapters against native releases and final distribution metadata."""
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
    selectors = ['m_8119_', 'm_5790_', 'm_8060_'] if args.platform == 'forge' else ['tick', 'onHitEntity', 'onHitBlock']
    classes = {
        'spell.sacredarrow.SacredArrow': ['getDamage', 'getPenetrateDamageMultiplier', 'getDuration'],
        'spell.sacredarrow.SacredArrowEntity': selectors + ['launch', 'updateHoming', 'isChasing'],
        'spell.senseevil.SenseEvil': ['getRange', 'collectUndeadEntities', 'collectUndeadSpawners'],
        'utility.BlockTools': ['tryPlaceBlockByEntity'],
    }
    for cls, methods in classes.items():
        code = subprocess.run([args.javap, '-p', '-s', '-classpath', str(native), 'jp.aquafactory.apprenticecodex.' + cls],
                              check=True, capture_output=True, text=True, encoding='utf8').stdout
        for method in methods:
            assert re.search(r'\b' + re.escape(method) + r'\(', code), (cls, method)
    official_names = {'sacred_arrow': '神圣之箭', 'mage_light': '法师微光', 'wizardlamp': '巫师灯', 'sense_evil': '邪恶感知'}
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
        bytecode = z.read('dev/ironsnouveau/mixin/ApprenticeSacredArrowMixin.class')
        for selector in selectors:
            assert selector.encode() in bytecode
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
        assert not any('ApprenticeHolyCases' in n or 'HolyTestPlatform' in n for n in names)
    print(json.dumps({'platform': args.platform, 'nativeSelectors': 'PASS', 'officialChineseNames': 'PASS',
                      'finalMixinClassesAndRefmap': 'PASS', 'metadataHintsAndDescriptions': 'PASS',
                      'noUpstreamContent': 'PASS'}))


if __name__ == '__main__':
    main()
