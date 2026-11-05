"""Validate the exact native hooks and final artifacts. Does not claim a runtime test."""
import argparse,json,re,subprocess,zipfile
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--platform',choices=['forge','neoforge'],required=True);p.add_argument('--artifact',type=Path,required=True);p.add_argument('--javap',required=True);a=p.parse_args()
root=Path(__file__).resolve().parent.parent;forge=a.platform=='forge';native=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar');cache={}
def code(name):
 if name not in cache:cache[name]=subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+name],check=True,capture_output=True,text=True,encoding='utf8').stdout
 return cache[name]
def body(cls,method):
 text=code(cls);m=re.search(r'^  (?:public|private|protected).*?\b'+re.escape(method)+r'\([^\n]*\);',text,re.M);assert m,(cls,method)
 end=re.search(r'^  (?:public|private|protected)',text[m.end():],re.M)
 return text[m.start():m.end()+end.start()] if end else text[m.start():]
tiro='spell.tirovolley.TiroVolley';musket='spell.tirovolley.TiroVolleyMusketEntity';pocket='spell.tamerspocket.TamersPocket';search='spell.searchbeacon.SearchBeaconSummoning'
for cls,methods in {
 tiro:['spawnDueMuskets','spawnMusket','findRandomForwardTarget','findNearestNearbyTarget','generateCandidate','pickSpawnPosition'],
 musket:['tickOnServer','setup','tryFire','hasClearShot','resolveCurrentDamage'],
 pocket:['isOwnedPetBy','findLookTarget','findNearbyOwnedPets','findDeployPositions','withdrawLockedPets','deployStoredPets','isSafeDeployPosition'],
 search:['resolveSummonPosition','validate','summonFromSpell']}.items():
 for method in methods:body(cls,method)
assert 'startGameTick' in code(tiro+'$TiroVolleyCastData')
mc={'getEyePosition':'m_146892_','getViewVector':'m_20252_','getBoundingBox':'m_20191_','distanceToSqr':'m_20280_','addFreshEntity':'m_7967_','getYRot':'m_146908_','getXRot':'m_146909_','blockPosition':'m_20183_'}
checks=[(tiro,m,'LivingEntity','getEyePosition','()Lnet/minecraft/world/phys/Vec3;') for m in ['pickSpawnPosition','generateCandidate','findRandomForwardTarget']]
checks += [(tiro,m,'LivingEntity','getViewVector','(F)Lnet/minecraft/world/phys/Vec3;') for m in ['generateCandidate','findRandomForwardTarget']]
checks += [(tiro,m,'LivingEntity','getBoundingBox','()Lnet/minecraft/world/phys/AABB;') for m in ['findNearestNearbyTarget','findRandomForwardTarget']]
checks += [(tiro,m,'Entity','distanceToSqr','(Lnet/minecraft/world/entity/Entity;)D') for m in ['lambda$findNearestNearbyTarget$3','lambda$findNearestNearbyTarget$5']]
checks += [(tiro,'spawnMusket','ServerLevel','addFreshEntity','(Lnet/minecraft/world/entity/Entity;)Z'),(pocket,'findDeployPositions','ServerPlayer','blockPosition','()Lnet/minecraft/core/BlockPos;')]
checks += [(musket,m,'LivingEntity',rot,'()F') for m in ['setup','tickOnServer'] for rot in ['getYRot','getXRot']]
for cls,method,owner,name,sig in checks:assert owner+'.'+(mc[name] if forge else name)+':'+sig in body(cls,method),(cls,method,owner,name)
for method in ['findRandomForwardTarget','lambda$findNearestNearbyTarget$4']:assert 'RaycastTools.hasLineOfSight:(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Z' in body(tiro,method)
assert 'RotationTools.calculateBehindPosition:(Lnet/minecraft/world/entity/Entity;DDD)Lnet/minecraft/world/phys/Vec3;' in body(tiro,'generateCandidate')
for token in ['GunSpellTracerPacket','MuzzleFlashParticleOptions','NO_KNOCKBACK','setFireRotationByVector']:assert token in body(musket,'tryFire')
for token in ['SearchBeaconRefundManager','setResetsSpellCooldownOnCancel','setSearchTuning']:assert token in code(search)
for token in ['createSpawnTag','tryAddFreshEntityWithPassengers' if not forge else 'm_8860_']:assert token in code(pocket),token
mixins=['TiroAccess','TiroDataAccess','TiroPoseMixin','TiroMusketMixin','SearchPlacementMixin','PocketAccess','PocketPlacementMixin']
with zipfile.ZipFile(a.artifact) as z:
 assert z.testzip() is None;files=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
 for cls in mixins:
  name='Apprentice'+cls;assert name in cfg['mixins'];assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+name+'.class')
 for name in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+name).replace('.','/')+'.class' in files
 for res in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert res in files
 if cfg.get('refmap'):assert cfg['refmap'] in files
 if forge:
  ref=json.loads(z.read(cfg['refmap']))['mappings']
  for cls,methods in {'TiroPoseMixin':['getEyePosition','getViewVector','getBoundingBox','distanceToSqr','addFreshEntity'],'TiroMusketMixin':['getYRot','getXRot'],'PocketPlacementMixin':['blockPosition']}.items():
   for method in methods:assert any(mc[method] in v for v in ref['dev/ironsnouveau/mixin/Apprentice'+cls].values()),(cls,method)
 for spell in ['tiro_volley','search_beacon','tamers_pocket']:
  for locale in ['zh_cn','en_us']:assert json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))['irons_nouveau.apprentice.'+spell]
  hints=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))
  assert 'ars_conflux:'+('channeling' if spell=='tiro_volley' else 'player_only') in hints['tags']
 assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'EvocationUtilityGameTests' in n for n in files)
print(json.dumps({'platform':a.platform,'nativeHooksMappingsAndResources':'PASS','runtime':'NOT RUN'}))
