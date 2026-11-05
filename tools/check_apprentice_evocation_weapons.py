"""Native release bytecode, production mappings and resource checks; no runtime claims."""
import argparse,json,subprocess,zipfile
from pathlib import Path
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('--platform',choices=['forge','neoforge'],required=True)
p.add_argument('--artifact',type=Path,required=True)
p.add_argument('--javap',required=True)
a=p.parse_args();root=Path(__file__).resolve().parent.parent;forge=a.platform=='forge'
native=root/('forge/libs/apprentice-codex-forge1201.jar' if forge else 'libs/apprentice-codex.jar');cache={}
def code(name):
 if name not in cache:cache[name]=subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+name],check=True,capture_output=True,text=True,encoding='utf8').stdout
 return cache[name]
checks={
 'spell.silentassassin.SilentAssassin':['private float getDamage()','onCastCompleteWithWeapon(net.minecraft.world.level.Level, int, net.minecraft.world.entity.LivingEntity, io.redspace.ironsspellbooks.api.magic.MagicData, boolean, jp.aquafactory.apprenticecodex.spell.silentassassin.SilentAssassinRifleEntity)','getHeadshotPercent','getFullHealthDamageBonusPercent','suppressNearbyAwareness'],
 'spell.lethalassault.LethalAssault':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)'],
 'spell.fujin.Fujin':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)'],
 'spell.silentassassin.SilentAssassinRifleEntity':['tickOnServer(net.minecraft.server.level.ServerLevel)','getStandbyPosition()','getIsReleased()','getRecoilTick()','GunSpellTracerPacket','MuzzleFlashParticleOptions','CRITICAL_SHOT'],
 'spell.lethalassault.LethalAssaultRifleEntity':['tickOnServer(net.minecraft.server.level.ServerLevel)','getStandbyPosition()','startFiring(float)','shouldFire(int)','GunSpellTracerPacket','MuzzleFlashParticleOptions'],
 'spell.fujin.FujinKatanaEntity':['tickOnServer(net.minecraft.server.level.ServerLevel)','getStandbyPosition()','private void fireSlash(net.minecraft.world.level.Level, net.minecraft.world.entity.LivingEntity)','SHOW_TRAIL','slash0to1','slash1to2','slash2to1'],
 'spell.fujin.FujinSlashProjectileEntity':['private void damageEntities(net.minecraft.world.phys.Vec3)','private boolean hasClearPathToTarget(net.minecraft.world.entity.Entity, net.minecraft.world.phys.Vec3)','getSquashProgress(float)','victimUuids','CombatOwnerResolver.createDamageSourcePreservingCurrentOwner'],
}
for cls,sigs in checks.items():
 for sig in sigs:assert sig in code(cls),(a.platform,cls,sig)
# Exact Minecraft method owners in upstream operands, not only matching method names.
methods={'getYRot':'m_146908_','getXRot':'m_146909_','getViewVector':'m_20252_','getEyePosition':'m_20299_','getBoundingBox':'m_20191_','addFreshEntity':'m_7967_'}
fujin=code('spell.fujin.FujinKatanaEntity');aim=code('utility.SummonedFirearmTools')
for method,sig,body in [('getYRot','()F',fujin),('getXRot','()F',fujin),('getViewVector','(F)Lnet/minecraft/world/phys/Vec3;',aim),('getEyePosition','(F)Lnet/minecraft/world/phys/Vec3;',aim),('getBoundingBox','()Lnet/minecraft/world/phys/AABB;',aim)]:
 assert 'LivingEntity.'+(methods[method] if forge else method)+':'+sig in body,method
assert 'Level.'+(methods['addFreshEntity'] if forge else 'addFreshEntity')+':(Lnet/minecraft/world/entity/Entity;)Z' in fujin
assert ('m_8119_' if forge else 'tick')+'()' in code('spell.fujin.FujinSlashProjectileEntity')
names={'silent_assassin':'静默刺客','lethal_assault':'致命突袭','fujin':'风神'}
with zipfile.ZipFile(native) as z:
 lang=json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
 for spell,name in names.items():
  assert lang['spell.apprenticecodex.'+spell]==name
  assert 'assets/apprenticecodex/textures/gui/spell_icons/'+spell+'.png' in z.namelist()
 for res in ['animations/fujin_katana.animation.json','geo/fujin_katana.geo.json','textures/entity/fujin_slash.png','models/item/silent_assassin_rifle.json','models/item/lethal_assault_rifle.json']:assert 'assets/apprenticecodex/'+res in z.namelist()
with zipfile.ZipFile(a.artifact) as z:
 assert z.testzip() is None;files=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
 for name in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+name).replace('.','/')+'.class' in files,name
 for name in ['SilentAccess','LethalAccess','FujinAccess','FujinPoseMixin','FujinProjectileMixin','AssistedAimMixin']:
  cls='Apprentice'+name;assert cls in cfg['mixins'];assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+cls+'.class')
 if cfg.get('refmap'):assert cfg['refmap'] in files
 if forge:
  ref=json.loads(z.read(cfg['refmap']))['mappings']
  for cls,keys in {'ApprenticeFujinPoseMixin':['getYRot','getXRot','addFreshEntity'],'ApprenticeAssistedAimMixin':['getViewVector','getEyePosition','getBoundingBox']}.items():
   for key in keys:assert any(methods[key] in v for v in ref['dev/ironsnouveau/mixin/'+cls].values()),(cls,key)
 for spell in names:
  for locale in ['zh_cn','en_us']:
   lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'));assert lang['irons_nouveau.apprentice.'+spell]
  hints=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))
  for tag in ['attack','receiver_self','receiver_ally','receiver_position']:assert 'ars_conflux:'+tag in hints['tags']
 for name in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert name in files
 assert b'native Fujin blade emission' in z.read('THIRD_PARTY_NOTICES.md')
 assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'EvocationWeaponsGameTests' in n for n in files)
print(json.dumps({'platform':a.platform,'nativeSignaturesInjectionOperandsAndResources':'PASS','runtime':'NOT RUN'}))
