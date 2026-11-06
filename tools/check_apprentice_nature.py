"""Validate the installed Codex API and final archives without starting Minecraft."""
import argparse,json,re,subprocess,zipfile
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--platform',choices=['forge','neoforge'],required=True);p.add_argument('--artifact',type=Path,required=True);p.add_argument('--javap',required=True);a=p.parse_args()
root=Path(__file__).resolve().parent.parent;forge=a.platform=='forge';jar=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar');cache={}
def code(cls):
 if cls not in cache:cache[cls]=subprocess.run([a.javap,'-p','-c','-s','-classpath',str(jar),'jp.aquafactory.apprenticecodex.'+cls],check=True,capture_output=True,text=True,encoding='utf8').stdout
 return cache[cls]
checks={
 'spell.healingbloom.HealingBloom':['getBloomHealth','getRange','getMatureIntervalTick','restorePlacement'],
 'spell.gracedrain.GracedRain':['getHealAmount','getEffectRadiusBlocks','getGrowthIntervalTicks'],
 'spell.heavenlyfist.HeavenlyFist':['getDamage','getRadius','getPressProcessCapacity'],
 'spell.terraresonance.TerraResonance':['getRange'],
 'spell.healingbloom.HealingBloomEntity':['damageUndead','setOwner','setAnchorPos','setEffectRange','setBloomMaxHealth','setFruitGrowthInterval'],
 'spell.healingbloom.HealingBloomManager':['hasManagedBloom','registerBloom'],
 'spell.gracedrain.GracedRainCloudEntity':['tickOnServer','findBlockAnchorCloudPosition','setFollowTarget','setAnchorBlock','setEffectRadiusBlocks','setGrowthIntervalTicks','setHealAmount'],
 'spell.heavenlyfist.HeavenlyFistFistEntity':['tickServer','impact','playImpactEffects'],
 'spell.terraresonance.TerraResonanceJobManager':['startPulsePair','startSearch'],
 'utility.CombatTools':['isProtectedCombatTarget']}
for cls,names in checks.items():
 for name in names:assert re.search(r'^  (?:public |private |protected )?(?:static )?[^\n]*\b'+name+r'\(',code(cls),re.M),(cls,name)
assert '(Lnet/minecraft/world/level/Level;Lio/redspace/ironsspellbooks/api/magic/MagicData;)Ljava/util/Optional;' in code('spell.healingbloom.HealingBloom')
assert 'private net.minecraft.core.BlockPos position;' in code('spell.healingbloom.HealingBloom$HealingBloomCastData')
record=code('spell.healingbloom.HealingBloomPlacementHelper$PlacementResult')
for field in ['private final net.minecraft.core.BlockPos blockPos;','private final net.minecraft.world.phys.Vec3 center;','private final net.minecraft.world.phys.AABB placementBox;']:assert field in record
bloom=code('spell.healingbloom.HealingBloomEntity')
assert 'CombatTools.getDamageSource:(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;' in bloom
for token in ['HealingBloomPulsePacket','Comfort','Fruit']:
 assert token.lower() in bloom.lower(),token
fist=code('spell.heavenlyfist.HeavenlyFistFistEntity')
for token in ['HeavenlyFistPulsePacket','HeavenlyFistPressingProcessor.processItems','HeavenlyFistCrystalHarvestProcessor.harvest','GRAVITY_BOUND','ImpactTremorBlockParticleOptions']:assert token in fist,token
rain=code('spell.gracedrain.GracedRainCloudEntity')
for token in ['ParticleTypes','applyCraftsmansDelightAgeEffect','applySpellHealing']:assert token in rain,token
if not forge:
 for token in ['FALLING_WATER','CAMPFIRE_COSY_SMOKE']:assert token in rain,token
search=code('spell.terraresonance.TerraResonanceJobManager')
for token in ['TerraResonancePulsePacket','TerraResonanceSearch.start','isSafeRecipient']:assert token in search,token
mixins=['BloomAccess','RainAccess','FistAccess','TerraAccess','BloomPayloadMixin','RainPayloadMixin','FistPayloadMixin','BloomDataAccess','BloomPlacementResult','NatureCombatMixin']
with zipfile.ZipFile(a.artifact) as z:
 assert z.testzip() is None;names=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
 for cls in mixins:
  name='Apprentice'+cls;assert name in cfg['mixins'];blob=z.read('dev/ironsnouveau/mixin/'+name+'.class');assert b'org/spongepowered/asm/mixin/Pseudo' in blob
 for cls in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+cls).replace('.','/')+'.class' in names
 for file in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert file in names
 if cfg.get('refmap'):assert cfg['refmap'] in names
 if forge:assert json.loads(z.read(cfg['refmap']))['mappings']
 for spell in ['healing_bloom','graced_rain','heavenly_fist','terra_resonance']:
  for locale in ['zh_cn','en_us']:assert json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))['irons_nouveau.apprentice.'+spell]
  tags=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))['tags']
  assert 'ars_conflux:receiver_position' in tags
  if spell=='terra_resonance':assert 'ars_conflux:player_only' in tags
 assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'ApprenticeNatureGameTests' in n for n in names)
print(json.dumps({'platform':a.platform,'nativeHooksAndFinalResources':'PASS','runtime':'NOT RUN'}))
