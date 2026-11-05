"""Verify actual optional-mod hooks and both final artifacts; does not launch Minecraft."""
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
 'spell.autoturret.AutoTurret':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)','private int getProjectileCount(int, net.minecraft.world.entity.LivingEntity)','private int getTurretHealth(int)','getRestockManaCost(int)'],
 'spell.autoturret.AutoTurretEntity':['private int restockManaCost;','private int discardDelayTick;','tickOnServer(net.minecraft.server.level.ServerLevel)','tryRestock(net.minecraft.server.level.ServerPlayer)','private void fire(net.minecraft.world.entity.Entity, net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.LivingEntity)','CombatTools.getDamageSource:(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;','isValidCombatTarget','HIT_SEQUENCE'],
 'spell.boundsword.BoundSword':['private float getWeaponDamage(int, net.minecraft.world.entity.LivingEntity)','int getDuration()'],
 'spell.boundbow.BoundBow':['int getDuration()','getPowerLevel(int, net.minecraft.world.entity.LivingEntity)'],
 'spell.boundsword.BoundSwordManager':['float, boolean)','getDuration:()I','EquipmentChangedPacket'],
 'spell.boundbow.BoundBowManager':['int, float)','getDuration:()I','EquipmentChangedPacket'],
 'spell.companiontrunk.CompanionTrunk':['private int getCompanionHealth(int, net.minecraft.world.entity.LivingEntity)'],
 'spell.companiontrunk.CompanionTrunkManager':['activate(net.minecraft.server.level.ServerPlayer, double)','tryDeactivate(net.minecraft.server.level.ServerPlayer)','recallNearOwner','CompanionTrunkInventory.isEmpty'],
 'item.boundweapon.BoundBowItem':['private static boolean canForgeArrow(net.minecraft.world.entity.player.Player)','private static void consumeForgeArrowMana(net.minecraft.world.entity.player.Player)'],
}
for cls,signatures in checks.items():
 for sig in signatures:assert sig in code(cls),(a.platform,cls,sig)
bow=code('item.boundweapon.BoundBowItem');forge=a.platform=='forge'
for name in (['m_7203_','m_5551_'] if forge else ['use','releaseUsing']):assert name+'(' in bow,name
spawn='m_7967_' if forge else 'addFreshEntity'
assert 'Level.'+spawn+':(Lnet/minecraft/world/entity/Entity;)Z' in bow
names={'auto_turret':'自动炮塔','companion_trunk':'随行宝箱','bound_sword':'召唤单手剑','bound_bow':'召唤战弓'}
with zipfile.ZipFile(native) as z:
 lang=json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
 for spell,name in names.items():
  assert lang['spell.apprenticecodex.'+spell]==name,(spell,lang.get('spell.apprenticecodex.'+spell))
  assert 'assets/apprenticecodex/textures/gui/spell_icons/'+spell+'.png' in z.namelist()
with zipfile.ZipFile(a.artifact) as z:
 assert z.testzip() is None
 files=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
 for mixin in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+mixin).replace('.','/')+'.class' in files,mixin
 for suffix in ['AutoTurretAccess','AutoTurretMixin','BoundDurationMixin','BoundSwordAccess','BoundBowItemMixin','TrunkAccess']:
  name='Apprentice'+suffix;assert name in cfg['mixins']
  assert b'org/spongepowered/asm/mixin/Pseudo' in z.read('dev/ironsnouveau/mixin/'+name+'.class')
 if cfg.get('refmap'):assert cfg['refmap'] in files
 if forge:
  ref=json.loads(z.read(cfg['refmap']))['mappings']
  assert any('m_7967_' in v for v in ref['dev/ironsnouveau/mixin/ApprenticeBoundBowItemMixin'].values())
 for cls in ['AutoTurretAdapter','BoundWeaponAdapter','BoundArrowBilling','CompanionTrunkAdapter']:
  assert 'dev/ironsnouveau/compat/apprentice/'+cls+'.class' in files
 for spell in names:
  for locale in ['zh_cn','en_us']:
   lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'));assert lang['irons_nouveau.apprentice.'+spell]
  hints=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))
  assert 'ars_conflux:'+('attack' if spell=='auto_turret' else 'player_only') in hints['tags']
 for name in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert name in files
 assert b'native turret placement/restocking' in z.read('THIRD_PARTY_NOTICES.md')
 assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'EvocationToolsGameTests' in n for n in files)
print(json.dumps({'platform':a.platform,'nativeSignaturesInjectionOperandsAndResources':'PASS','runtime':'NOT RUN'}))
