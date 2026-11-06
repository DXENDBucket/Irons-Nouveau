"""Verify final native equipment/lens entrypoints, optional boundaries and Forge production mappings."""
import argparse,json,re,subprocess,zipfile
from pathlib import Path
p=argparse.ArgumentParser()
p.add_argument('--platform',choices=['forge','neoforge'],required=True)
p.add_argument('--artifact',type=Path,required=True)
p.add_argument('--javap',required=True)
a=p.parse_args();root=Path(__file__).resolve().parent.parent;forge=a.platform=='forge'
native=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar')
def code(cls):
    return subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+cls],check=True,capture_output=True,text=True,encoding='utf8').stdout
for cls,tokens in {
 'spell.paletteshift.PaletteShift':['checkPreCastConditions','PALETTE_RECEPTION'],
 'spell.paletteshift.PaletteShiftReceptionEvent':['onSpellPreCast','applyPastelAffinity','applyReceptionEffects'],
 'spell.echocast.EchoCast':['checkPreCastConditions','maxEchoAmplifier','ECHO_SPELL'],
 'spell.soulconversion.SoulConversion':['isEnabled','checkPreCastConditions'] if forge else ['isEnabled','failureKey','recoverFully'],
 'compat.malum.MalumStaffChargeBridge':['isAvailable','clearHeldCooldowns'] if forge else ['isAvailable','needsRecovery','recoverFully'],
 'spell.otherworldlens.OtherworldLens':['static float getRange()','onServerPreCast','onServerCastTick','onServerCastComplete','serverSideCancelCast'],
 'spell.otherworldlens.OtherworldLens$OtherworldLensCastData':['java.util.UUID sessionId'],
 'spell.otherworldlens.OtherworldLensTargetSafety':['validate','LivingEntity.'+('m_19907_' if forge else 'pick')],
 'spell.otherworldlens.OtherworldLensClientController':['isCastingOtherworldLens(net.minecraft.world.entity.player.Player)'],
 'spell.otherworldlens.OtherworldLensSessionManager':['finish','java.util.UUID','destroyBlock' if not forge else 'm_46961_'],
}.items():
    value=code(cls)
    for token in tokens:assert token in value,(cls,token)
catalog=(root/'common/src/main/java/dev/ironsnouveau/compat/apprentice/ApprenticeManualCatalog.java').read_text()
owned=set(re.findall(r'"([a-z0-9_]+)"',catalog.split('java.util.Set.of(',1)[1].split(').contains',1)[0]));assert len(owned)==94,len(owned)
mixins=['ApprenticeLensAccess','ApprenticeLensSafetyAccess','ApprenticeLensDataAccess','ApprenticeLensSafetyMixin','ApprenticeLensCancelMixin','ApprenticeLensCleanupMixin']
with zipfile.ZipFile(a.artifact) as z,zipfile.ZipFile(native) as up:
    assert z.testzip() is None;names=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
    for cls in mixins+['ApprenticeLensClientMixin']:
        assert cls in cfg['mixins']+cfg['client']
        assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+cls+'.class')
    assert 'ApprenticeLensClientMixin' not in cfg['mixins']
    if forge:
        maps=json.loads(z.read(cfg['refmap']))['mappings']
        for cls,method in [('ApprenticeLensSafetyMixin','pick'),('ApprenticeLensCleanupMixin','getBlockState')]:
            mapping=maps['dev/ironsnouveau/mixin/'+cls]
            assert any(method+'(' in k and 'm_' in v for k,v in mapping.items()),mapping
    for path in ['dev/ironsnouveau/network/LensStatePayload.class','dev/ironsnouveau/client/LensClientState.class','LICENSE','THIRD_PARTY_NOTICES.md','pack.mcmeta']:assert path in names,path
    for locale in ['zh_cn','en_us']:
        lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'));native_lang=json.loads(up.read('assets/apprenticecodex/lang/'+locale+'.json'))
        for spell in ['palette_shift','echo_cast','otherworld_lens','soul_conversion']:
            assert lang['irons_nouveau.apprentice.'+spell] and native_lang['spell.apprenticecodex.'+spell]
            hints=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))
            assert 'ars_conflux:player_only' in hints['tags']
    blob=z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
    for item in [b'pastel_staff',b'multicast_echo_staff',b'mana_soul_transducer']:assert item in blob,item
    assert b'LensStatePayload' in z.read('dev/ironsnouveau/platform/ClientPackets.class')
    assert not any(n.startswith(('jp/aquafactory/','com/sammy/malum/','assets/apprenticecodex/','data/apprenticecodex/','libs/','data/irons_nouveau_apprentice_eldritch_final/')) or 'ApprenticeEldritchFinalGameTests' in n for n in names)
print(json.dumps({'platform':a.platform,'nativeAPI_mapping_resources':'PASS','manualNativeSpells':len(owned)}))
