"""Inspect real native bytecode and packaged optional hooks; not a runtime test."""
import argparse,json,re,subprocess,zipfile
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--platform',choices=['forge','neoforge'],required=True);p.add_argument('--artifact',type=Path,required=True);p.add_argument('--javap',required=True);a=p.parse_args()
root=Path(__file__).resolve().parent.parent;forge=a.platform=='forge';native=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar');cache={}
def code(name):
 if name not in cache:cache[name]=subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+name],check=True,capture_output=True,text=True,encoding='utf8').stdout
 return cache[name]
def method(cls,name):
 text=code(cls);m=re.search(r'^  (?:public |private |protected )?(?:static )?[^\n]*?\b'+re.escape(name)+r'\([^\n]*\);',text,re.M);assert m,(cls,name)
 return text[m.start():]
linear='spell.linearbuild.LinearBuild';edge='spell.edgedancer.EdgeDancer';manager='spell.edgedancer.EdgeDancerManager';broom='spell.callbroom.CallBroomDeploymentManager'
for cls,names in {linear:['getAdditionalPlaceManaCost','isWithinAxisRange','collectLinePositions','tryPlaceAt','onCast'],edge:['getDuration','onCast','onRecastFinished'],manager:['activate','deactivate','hasActiveEdgeDancer'],broom:['execute']}.items():
 for name in names:method(cls,name)
for field in ['private net.minecraft.core.BlockPos hitBlockPos;','private net.minecraft.core.Direction hitFace;']:assert field in code(linear+'$LinearBuildCastData')
assert 'AbstractSpell.onCast:(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V' in code(linear)
for token in ['setStoredOffhandStack','addRecast','SyncEdgeDancerStatePacket']:assert token in code(manager),token
for token in ['BroomCurioSupport','BroomDeploymentState','AbstractBroomEntity']:assert token in code(broom),token
with zipfile.ZipFile(native) as z:
 native_names=json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
 for item in ['spell_side_edge','floatmount_broom','hoverride_broom']:assert 'item.apprenticecodex.'+item in native_names,item
with zipfile.ZipFile(a.artifact) as z:
 assert z.testzip() is None;files=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
 for name in ['ApprenticeEdgeMixin','ApprenticeLinearMixin','ApprenticeLinearAccess','ApprenticeLinearDataAccess']:
  assert name in cfg['mixins'];assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+name+'.class')
 for name in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+name).replace('.','/')+'.class' in files
 for res in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert res in files
 if cfg.get('refmap'):assert cfg['refmap'] in files
 if forge:
  ref=json.loads(z.read(cfg['refmap']))['mappings'];assert ref
  # New injection selectors are upstream-owned, non-obfuscated methods/fields, remap=false.
  assert b'm_7500_' in z.read('dev/ironsnouveau/mixin/NativeSelfManagerMixin.class'), 'Creative check must be reobfuscated'
 for spell in ['edge_dancer','linear_build','call_broom']:
  for locale in ['zh_cn','en_us']:assert json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))['irons_nouveau.apprentice.'+spell]
  hints=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))
  assert 'ars_conflux:player_only' in hints['tags']
 tag='data/irons_nouveau/tags/'+('items' if forge else 'item')+'/apprentice_brooms.json'
 assert {x['id'] for x in json.loads(z.read(tag))['values']}=={'apprenticecodex:floatmount_broom','apprenticecodex:hoverride_broom'}
 assert all(not x['required'] for x in json.loads(z.read(tag))['values'])
 assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'EvocationFinalGameTests' in n for n in files)
print(json.dumps({'platform':a.platform,'nativeHooksResourcesAndPackaging':'PASS','runtime':'NOT RUN'}))
