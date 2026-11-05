"""Verify actual native methods and final packaged Ender lifecycle hooks. Does not start Minecraft."""
import argparse, json, subprocess, zipfile
from pathlib import Path
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('--platform',choices=['forge','neoforge'],required=True)
p.add_argument('--artifact',type=Path,required=True)
p.add_argument('--javap',required=True)
a=p.parse_args();root=Path(__file__).resolve().parent.parent
native=root/('forge/libs/apprentice-codex-forge1201.jar' if a.platform=='forge' else 'libs/apprentice-codex.jar')
def code(name):
 return subprocess.run([a.javap,'-p','-c','-s','-classpath',str(native),'jp.aquafactory.apprenticecodex.'+name],check=True,capture_output=True,text=True,encoding='utf8').stdout
checks={
 'spell.mantisleap.MantisLeap':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)','onClientCast','onCastNoWeapon','onCastCompleteWithWeapon'],
 'spell.demicreatorwings.DemicreatorWings':['int getActivateArea(int, net.minecraft.world.entity.LivingEntity)','int getDuration(int, net.minecraft.world.entity.LivingEntity)'],
 'spell.demicreatorwings.DemicreatorWingsManager':['ensureFlightGranted(net.minecraft.server.level.ServerPlayer)'],
 'spell.quickblink.QuickBlinkRuntime':['begin(net.minecraft.server.level.ServerPlayer, double)','active(net.minecraft.world.entity.player.Player)'],
 'spell.servantgaze.ServantGaze':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)','private double getRadius()'],
 'spell.servantgaze.ServantGazeManager':['validate(jp.aquafactory.apprenticecodex.spell.servantgaze.ServantGazeStaffEntity)'],
 'spell.servantgaze.ServantGazeStaffEntity':['private long expirationGameTime;','private double radius;','private int attackManaCost;','private int attackSetTick;','private final java.util.List<net.minecraft.world.phys.Vec3> pendingTargets;','SHOOTING;','private boolean hasLineOfSight(net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.LivingEntity)','tickOnServer(net.minecraft.server.level.ServerLevel)','private void selectTargets(net.minecraft.server.level.ServerLevel, net.minecraft.server.level.ServerPlayer)','private void firePendingShot(net.minecraft.server.level.ServerLevel, net.minecraft.server.level.ServerPlayer)','onAntiMagic(io.redspace.ironsspellbooks.api.magic.MagicData)','discardForLifecycle()','ServantGazeProjectileEntity."<init>":(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;F)V'],
 'spell.anchorblink.AnchorBlink':['private float getDamage(int, net.minecraft.world.entity.LivingEntity)','private float getSpeed()','private float getAnchorEstablishmentRange(int, net.minecraft.world.entity.LivingEntity)'],
 'spell.rifthole.RiftHoleBlockEntity':['getOriginalState()','initialize(net.minecraft.world.level.block.state.BlockState, java.util.UUID, java.util.UUID, long)'],
}
for cls,signatures in checks.items():
 text=code(cls)
 for sig in signatures:assert sig in text,(a.platform,cls,sig)
anchor=code('spell.anchorblink.AnchorBlinkDaggerEntity')
assert ('m_5790_' if a.platform=='forge' else 'onHitEntity')+'(net.minecraft.world.phys.EntityHitResult)' in anchor
assert 'CombatTools.getDamageSource:(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;' in anchor
names={'mantis_leap':'螳螂突袭','rift_hole':'裂隙通道','demicreator_wings':'造物者之翼','anchor_blink':'锚点闪现','servant_gaze':'侍从凝视','quick_blink':'迅捷闪现'}
with zipfile.ZipFile(native) as z:
 lang=json.loads(z.read('assets/apprenticecodex/lang/zh_cn.json'))
 for spell,name in names.items():
  assert lang['spell.apprenticecodex.'+spell]==name
  assert 'assets/apprenticecodex/textures/gui/spell_icons/'+spell+'.png' in z.namelist()
 assert lang['item.apprenticecodex.spell_side_edge']=='法术侧刃'
mixins={'ApprenticeMantisAccess':b'getDamage','ApprenticeWingsAccess':b'getActivateArea','ApprenticeServantAccess':b'getRadius','ApprenticeServantManagerMixin':b'validate','ApprenticeServantStaffAccess':b'discardForLifecycle','ApprenticeServantStaffMixin':b'firePendingShot','ApprenticeAnchorAccess':b'getAnchorEstablishmentRange','ApprenticeAnchorDamageMixin':b'm_5790_'}
with zipfile.ZipFile(a.artifact) as z:
 assert z.testzip() is None
 files=set(z.namelist());cfg=json.loads(z.read('irons_nouveau.mixins.json'))
 for mixin in cfg['mixins']+cfg.get('client',[]):assert (cfg['package']+'.'+mixin).replace('.','/')+'.class' in files,mixin
 for mixin,selector in mixins.items():
  assert mixin in cfg['mixins']
  data=z.read('dev/ironsnouveau/mixin/'+mixin+'.class')
  assert selector in data and b'org/spongepowered/asm/mixin/Pseudo' in data,mixin
 if cfg.get('refmap'):assert cfg['refmap'] in files
 if a.platform=='forge':
  ref=json.loads(z.read(cfg['refmap']))['mappings']['dev/ironsnouveau/mixin/ApprenticeRiftTickerMixin']
  assert 'm_156406_' in ref['updateBlockEntityTicker']
  assert any('m_142354_' in v for v in ref.values())
 for cls in ['MantisLeapAdapter','RiftHoleAdapter','DemicreatorWingsAdapter','AnchorBlinkAdapter','ServantGazeAdapter','QuickBlinkAdapter']:
  assert 'dev/ironsnouveau/compat/apprentice/'+cls+'.class' in files
 assert b'apprenticecodex:spell_side_edge' in z.read('dev/ironsnouveau/compat/NativeGlyphResources.class')
 for spell in names:
  for locale in ['zh_cn','en_us']:
   lang=json.loads(z.read('assets/irons_nouveau/lang/'+locale+'.json'));assert lang['irons_nouveau.apprentice.'+spell]
  hints=json.loads(z.read('data/irons_nouveau/conflux/glyph_abilities/glyph_native/apprenticecodex/'+spell+'.json'))
  assert 'ars_conflux:player_only' in hints['tags']
 for name in ['pack.mcmeta','LICENSE','THIRD_PARTY_NOTICES.md']:assert name in files
 assert b'hovering-staff target selection/payment' in z.read('THIRD_PARTY_NOTICES.md')
 assert not any(n.startswith(('jp/aquafactory/','assets/apprenticecodex/','data/apprenticecodex/','libs/')) or 'EnderFinalGameTests' in n for n in files)
print(json.dumps({'platform':a.platform,'nativeSignaturesAndResources':'PASS','runtime':'NOT RUN'}))
