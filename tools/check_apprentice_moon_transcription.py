"""Check real native entrypoints and Forge production mappings for Moon Light / Mana Transcription."""
import argparse
import json
import subprocess
import zipfile
from pathlib import Path

p=argparse.ArgumentParser()
p.add_argument('--platform',choices=['forge','neoforge'],required=True)
p.add_argument('--artifact',type=Path,required=True)
p.add_argument('--javap',required=True)
a=p.parse_args(); root=Path(__file__).resolve().parent.parent; forge=a.platform=='forge'
native=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar')
def code(cls):
    return subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+cls],
                          check=True,capture_output=True,text=True,encoding='utf8').stdout
moon=code('spell.moonlight.MoonLight')
for token in ['float getDamage(int, net.minecraft.world.entity.LivingEntity)','double getDistance(int)', 'spawnChargeCut', 'onCastCompleteWithWeapon']:
    assert token in moon,token
blade=code('spell.moonlight.MoonLightKatanaEntity')
for token in ['getStandbyPosition', 'tickOnServer', 'slash', 'SHOW_TRAIL', 'MoonLightCounterspellEffect.applyAfterSuccessfulDamage']:
    assert token in blade,token
cut=code('spell.moonlight.MoonLightChargeCutEntity')
for token in [('m_8119_' if forge else 'tick()'),'applyDamageAlongSegment','damagedEntityIds','MoonLightCounterspellEffect.applyAfterSuccessfulDamage','setup']:
    assert token in cut,token
transcribe=code('spell.manatranscription.ManaTranscription')
for token in ['checkPreCastConditions','onServerPreCast','onCast','finishExtraction','finishRepairCostReset','matchesHands','matchesResolution']:
    assert token in transcribe,token

with zipfile.ZipFile(a.artifact) as z,zipfile.ZipFile(native) as upstream:
    assert z.testzip() is None
    names=set(z.namelist()); config=json.loads(z.read('irons_nouveau.mixins.json'))
    for name in ['ApprenticeMoonLightAccess','ApprenticeMoonLightSpawnMixin','ApprenticeMoonLightKatanaMixin','ApprenticeMoonLightCutMixin']:
        assert name in config['mixins']
        assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+name+'.class')
    if forge:
        maps=json.loads(z.read(config['refmap']))['mappings']
        for name,methods in {'ApprenticeMoonLightSpawnMixin':['getLookAngle','position','getYRot','getXRot','addFreshEntity'],
                             'ApprenticeMoonLightKatanaMixin':['getYRot','getXRot']}.items():
            mapping=maps['dev/ironsnouveau/mixin/'+name]
            for method in methods:
                assert any(method+'(' in key and 'm_' in value for key,value in mapping.items()),(name,method,mapping)
    for locale in ['en_us','zh_cn']:
        lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))
        native_lang=json.loads(upstream.read('assets/apprenticecodex/lang/'+locale+'.json'))
        for spell in ['moon_light','mana_transcription']:
            assert lang['irons_nouveau.apprentice.'+spell] and native_lang['spell.apprenticecodex.'+spell]
            assert json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))['tags']
    for name in ['LICENSE','THIRD_PARTY_NOTICES.md','pack.mcmeta']:assert name in names
    assert not any(name.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/','data/irons_nouveau_apprentice_moon_transcription/'))
                   or 'ApprenticeMoonTranscriptionGameTests' in name for name in names)
print(json.dumps({'platform':a.platform,'nativeAPI_mapping_resources':'PASS'}))
