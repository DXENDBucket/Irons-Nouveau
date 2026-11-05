package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import dev.arsconflux.api.projectile.ArsTrajectory;
import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.magicspear.MagicSpearMissileEntity;
import jp.aquafactory.apprenticecodex.spell.artisansmash.ArtisanSmashShellEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
public final class FireProjectileExecution implements CastExecution {
 private final Projectile projectile;private ArsTrajectory motion;private EntityProjectileSpell carrier;private Vec3 burstPoint;
 public FireProjectileExecution(ServerLevel world,boolean spear){projectile=spear?new MagicSpearMissileEntity(EntityRegistry.MAGIC_SPEAR_MISSILE.get(),world):new ArtisanSmashShellEntity(EntityRegistry.ARTISAN_SMASH_SHELL.get(),world);}
 public CastExecution withTrajectory(EntityProjectileSpell value){carrier=value;motion=new ArsTrajectory(projectile,value);return this;}
 public EntityProjectileSpell trajectory(){return carrier;}
 public boolean start(CastSession session){
  var spell=SpellRegistry.getSpell(session.plan().spellId());int level=session.plan().spellLevel();var aim=session.aim();
  projectile.setOwner(session.damageOwner());projectile.setPos(aim.origin());
  if(projectile instanceof MagicSpearMissileEntity missile){
   var target=jp.aquafactory.apprenticecodex.utility.CombatTools.findLookCombatTarget(session.executor(),64,1);
   var side=new Vec3(0,1,0).cross(aim.direction());if(side.lengthSqr()<1e-8)side=new Vec3(1,0,0);
   missile.setup(((ApprenticeFireSpearAccess)spell).ironsNouveau$damage(level,session.caster()),aim.direction(),side.normalize(),target);
   if(motion!=null)((FireSpearControl)missile).ironsNouveau$boost();
  }else{
   var access=(ApprenticeFireSmashAccess)spell;var shell=(ArtisanSmashShellEntity)projectile;
   shell.setCombatOwnerUuid(session.damageOwner().getUUID());
   shell.setup(access.ironsNouveau$damage(level,session.caster()),(float)(access.ironsNouveau$radius(level,session.caster())+dev.ironsnouveau.bridge.AugmentScaling.radius(session.plan().modifiers().aoe())),aim.direction(),(float)(1.5*session.plan().modifiers().speedMultiplier()));
  }
  dev.arsconflux.api.damage.NativeSpellDamage.bind(projectile,session.context());
  var state=(FireProjectileState)projectile;state.ironsNouveau$session(session);
  if(motion==null)return session.world().addFreshEntity(projectile);
  return motion.start(session.world(),()->state.ironsNouveau$arsDriven(true),hit->session.activate(()->{
   if(!bursting())state.ironsNouveau$hit(hit);
   if(bursting()){burstPoint=projectile.position();state.ironsNouveau$arsDriven(false);}return true;
  }));
 }
 private boolean bursting(){return projectile instanceof MagicSpearMissileEntity e?e.isBursting():((ArtisanSmashShellEntity)projectile).isBursting();}
 public boolean tick(CastSession session){
  if(bursting()||motion==null)return projectile.isRemoved();
  boolean done=motion.tick(session.world());if(bursting()){projectile.setPos(burstPoint==null?projectile.position():burstPoint);projectile.setDeltaMovement(Vec3.ZERO);return false;}return done;
 }
 public Vec3 incomingDirection(){return motion==null?projectile.getDeltaMovement():motion.incomingDirection();}
 public void close(CastSession s,CastSession.EndReason reason){((FireProjectileState)projectile).ironsNouveau$session(null);if(motion!=null)motion.close();else projectile.discard();}
}
