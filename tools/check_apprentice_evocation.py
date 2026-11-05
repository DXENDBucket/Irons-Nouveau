"""Check native release signatures, injection operands and final release packaging without starting Minecraft."""
import argparse,json,subprocess,zipfile
from pathlib import Path
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('--platform',choices=['forge','neoforge'],required=True)
p.add_argument('--artifact',type=Path,required=True)
p.add_argument('--javap',required=True)
a=p.parse_args();root=Path(__file__).resolve().parent.parent
native=root/('forge/libs/apprentice-codex-forge1201.jar' if a.platform=='forge' else 'libs/apprentice-codex.jar')
cache={}
def code(name):
 if name not in cache:cache[name]=subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+name],check=True,capture_output=True,text=True,encoding='utf8').stdout
 return cache[name]
checks={
 'spell.archermultiple.ArcherMultiple':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)','private int getSummonCount()','int getDuration()'],
 'spell.archermultiple.ArcherMultipleManager':['validate(jp.aquafactory.apprenticecodex.spell.archermultiple.ArcherMultipleBowEntity)'],
 'spell.archermultiple.ArcherMultipleBowEntity':['private long expirationGameTime;','tickOnServer(net.minecraft.server.level.ServerLevel)','private void fire(net.minecraft.world.entity.Entity, net.minecraft.world.level.Level)','private net.minecraft.world.entity.Entity searchAutoTarget(net.minecraft.world.level.Level)','HIT_SEQUENCE','HIT_POSITION_X','CombatTools.applyDamage'],
 'spell.slashblade.SlashBlade':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)','private float getBlockPenetrationDamageMultiplier(int)'],
 'spell.slashblade.SlashBladeKatanaEntity':['refreshAttackPose(net.minecraft.world.entity.LivingEntity)','slash(net.minecraft.world.level.Level)','SHOW_TRAIL','quickdraw'],
 'spell.precisionjack.PrecisionJack':['private float getDamage()','private int getLootingBonus(int, net.minecraft.world.entity.LivingEntity)','private int getDuplicateDropChancePercent(int, net.minecraft.world.entity.LivingEntity)'],
 'spell.precisionjack.PrecisionJackKnifeEntity':['getStandbyPosition()','slice(net.minecraft.world.level.Level)','tickOnServer(net.minecraft.server.level.ServerLevel)','SHOW_TRAIL','slice'],
 'spell.featherrush.FeatherRush':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)','private int getTargetRpm(int, net.minecraft.world.entity.LivingEntity)','markActiveState','clearActiveState','onCastTickWithWeapon','getBackwardDirection','RotationTools.getFlatForward:(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/phys/Vec3;'],
 'spell.featherrush.FeatherRushWingEntity':['tickOnServer(net.minecraft.server.level.ServerLevel)'],
 'spell.featherrush.FeatherRushProjectileEntity':['private int backwardTicksRemaining;','private boolean forwardDirectionFixed;','private net.minecraft.world.phys.Vec3 forwardDirection;','lockForwardDirectionByOwnerLook()','updateVelocity()','(net.minecraft.world.entity.EntityType<? extends jp.aquafactory.apprenticecodex.spell.featherrush.FeatherRushProjectileEntity>, net.minecraft.world.level.Level, net.minecraft.world.entity.LivingEntity)'],
}
for cls,signatures in checks.items():
 for sig in signatures:assert sig in code(cls),(a.platform,cls,sig)
feather=code('spell.featherrush.FeatherRushProjectileEntity')
for method,arg in [('tick',''),('onHitEntity','net.minecraft.world.phys.EntityHitResult'),('onHitBlock','net.minecraft.world.phys.BlockHitResult')]:
 name={'tick':'m_8119_','onHitEntity':'m_5790_','onHitBlock':'m_8060_'}[method] if a.platform=='forge' else method
 assert name+'('+arg+')' in feather,(a.platform,method)
yaw='m_146908_' if a.platform=='forge' else 'getYRot'
look='m_20154_' if a.platform=='forge' else 'getLookAngle'
assert code('spell.archermultiple.ArcherMultipleBowEntity').count('LivingEntity.'+yaw+':()F')==2
assert 'LivingEntity.'+look+':()Lnet/minecraft/world/phys/Vec3;' in code('spell.featherrush.FeatherRush')
names={'archer_multiple':'多重魔弓','feather_rush':'羽刃风暴','slash_blade':'斩击之刃','precision_jack':'精准利刃'}
with zipfile.ZipFile(native) as z:
 lang=json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
 for spell,name in names.items():
  assert lang['spell.apprenticecodex.'+spell]==name
  assert 'assets/apprenticecodex/textures/gui/spell_icons/'+spell+'.png' in z.namelist()
with zipfile.ZipFile(a.artifact) as z:
 assert z.testzip() is None
 files=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
 for mixin in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+mixin).replace('.','/')+'.class' in files,mixin
 for mixin in ['ArcherAccess','ArcherBowAccess','ArcherManagerMixin','ArcherBowMixin','SlashAccess','SlashPoseMixin','PrecisionAccess','PrecisionPoseMixin','FeatherAccess','FeatherWingMixin','FeatherSpellMixin','FeatherProjectileMixin']:
  name='Apprentice'+mixin;assert name in cfg['mixins']
  assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+name+'.class')
 if cfg.get('refmap'):assert cfg['refmap'] in files
 if a.platform=='forge':
  ref=json.loads(z.read(cfg['refmap']))['mappings']
  assert any('m_146908_' in v for v in ref['dev/ironsnouveau/mixin/ApprenticeArcherBowMixin'].values())
  assert any('m_20154_' in v for v in ref['dev/ironsnouveau/mixin/ApprenticeFeatherSpellMixin'].values())
 for cls in ['ArcherMultipleAdapter','EvocationBladeAdapter','FeatherRushAdapter','FeatherProjectileAdapter','FeatherProjectileExecution']:
  assert 'dev/ironsnouveau/compat/apprentice/'+cls+'.class' in files
 ice=z.read('dev/ironsnouveau/mixin/ApprenticeIceProjectileMixin.class')
 for target in [b'FeatherRushProjectileEntity',b'm_8119_',b'm_5790_',b'm_8060_']:assert target in ice
 for spell in names:
  for locale in ['zh_cn','en_us']:
   lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'));assert lang['irons_nouveau.apprentice.'+spell]
  hints=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))
  assert 'ars_conflux:attack' in hints['tags']
 for locale in ['zh_cn','en_us']:
  lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'))
  for suffix in ['name','description']:assert lang['irons_nouveau.apprentice.feather_rush.projectile.'+suffix]
 assert 'data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/feather_rush_projectile.json' in files
 for name in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert name in files
 assert b'Evocation bow lifecycle' in z.read('THIRD_PARTY_NOTICES.md')
 assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'EvocationGameTests' in n for n in files)
print(json.dumps({'platform':a.platform,'nativeSignaturesInjectionOperandsAndResources':'PASS','runtime':'NOT RUN'}))
