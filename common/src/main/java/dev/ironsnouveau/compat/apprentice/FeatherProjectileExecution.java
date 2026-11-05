package dev.ironsnouveau.compat.apprentice;
import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import dev.arsconflux.api.projectile.ArsTrajectory;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeFeatherAccess;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.featherrush.FeatherRushProjectileEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.Vec3;
public final class FeatherProjectileExecution implements CastExecution {
 private final FeatherRushProjectileEntity feather;private ArsTrajectory motion;private EntityProjectileSpell carrier;
 public FeatherProjectileExecution(ServerLevel world){feather=new FeatherRushProjectileEntity(EntityRegistry.FEATHER_RUSH_PROJECTILE.get(),world);}
 public CastExecution withTrajectory(EntityProjectileSpell value){carrier=value;motion=new ArsTrajectory(feather,value);return this;}
 public EntityProjectileSpell trajectory(){return carrier;}
 public boolean start(CastSession session){
  feather.setOwner(session.damageOwner());feather.setPos(session.aim().origin());
  feather.setDamage(((ApprenticeFeatherAccess)SpellRegistry.getSpell(session.plan().spellId())).ironsNouveau$damage(session.plan().spellLevel(),session.caster()));
  ((FeatherFlight)feather).ironsNouveau$straight(session.aim().direction(),session.plan().modifiers().speedMultiplier());
  dev.arsconflux.api.damage.NativeSpellDamage.bind(feather,session.context());
  var state=(IceProjectileState)feather;state.ironsNouveau$session(session);
  if(motion==null)return session.world().addFreshEntity(feather);
  return motion.start(session.world(),()->state.ironsNouveau$arsDriven(true),hit->session.activate(()->{state.ironsNouveau$hit(hit);return true;}));
 }
 public boolean tick(CastSession session){if(motion==null)return feather.isRemoved();boolean done=motion.tick(session.world());ProjectileUtil.rotateTowardsMovement(feather,1);return done;}
 public Vec3 incomingDirection(){return motion==null?feather.getDeltaMovement():motion.incomingDirection();}
 public void close(CastSession session,CastSession.EndReason reason){((IceProjectileState)feather).ironsNouveau$session(null);if(motion!=null)motion.close();else feather.discard();}
}
