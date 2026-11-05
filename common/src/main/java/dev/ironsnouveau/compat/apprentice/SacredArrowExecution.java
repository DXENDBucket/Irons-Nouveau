package dev.ironsnouveau.compat.apprentice;
import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import dev.arsconflux.api.projectile.ArsTrajectory;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeSacredArrowAccess;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.sacredarrow.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;
/** Native payload, including mark selection and tracking penetration; only Ars carriers drive special motion. */
public final class SacredArrowExecution implements CastExecution {
 private final SacredArrowEntity arrow;private ArsTrajectory motion;private EntityProjectileSpell carrier;
 public SacredArrowExecution(ServerLevel world){arrow=new SacredArrowEntity(EntityRegistry.SACRED_ARROW.get(),world);}
 public CastExecution withTrajectory(EntityProjectileSpell value){carrier=value;motion=new ArsTrajectory(arrow,value);return this;}
 public EntityProjectileSpell trajectory(){return carrier;}
 private static Vec3 direction(CastSession s){var d=s.aim().direction();return d.lengthSqr()>1e-8?d.normalize():dev.arsconflux.api.execution.ExecutionAnchor.viewDirection(s.executor()==null?s.caster():s.executor());}
 public static LivingEntity selectTarget(CastSession s){
  var aim=s.aim();var forward=direction(s);
  return s.world().getEntitiesOfClass(LivingEntity.class,s.caster().getBoundingBox().move(aim.origin().subtract(s.caster().position())).inflate(48),e->
    SacredArrowEntity.isLiveTarget(e,s.damageOwner())&&!dev.arsconflux.api.targeting.Allies.areAllies(s.caster(),e)
    &&HolyPlatform.marked(e)&&forward.dot(e.getBoundingBox().getCenter().subtract(aim.origin()).normalize())>=.4999999)
   .stream().min(Comparator.<LivingEntity>comparingDouble(e->e.position().distanceToSqr(aim.origin())).thenComparingInt(LivingEntity::getId)).orElse(null);
 }
 public boolean start(CastSession s){
  var spell=(SacredArrow)SpellRegistry.getSpell(s.plan().spellId());var access=(ApprenticeSacredArrowAccess)spell;
  var direction=direction(s);
  arrow.launch(s.damageOwner(),s.aim().origin(),direction,access.ironsNouveau$damage(s.plan().spellLevel(),s.caster()),access.ironsNouveau$penetration(),spell.getDuration(),selectTarget(s));
  arrow.setDeltaMovement(arrow.getDeltaMovement().scale(s.plan().modifiers().speedMultiplier()));
  dev.arsconflux.api.damage.NativeSpellDamage.bind(arrow,s.context());var state=(SacredArrowState)(Object)arrow;state.ironsNouveau$session(s);
  if(motion==null)return s.world().addFreshEntity(arrow);
  return motion.start(s.world(),()->state.ironsNouveau$arsDriven(true),hit->s.activate(()->{state.ironsNouveau$hit(hit);return true;}));
 }
 public boolean tick(CastSession s){if(motion==null)return arrow.isRemoved();boolean done=motion.tick(s.world());ProjectileUtil.rotateTowardsMovement(arrow,1);return done||arrow.isRemoved();}
 public Vec3 incomingDirection(){return motion==null?arrow.getDeltaMovement():motion.incomingDirection();}
 public void close(CastSession s,CastSession.EndReason reason){((SacredArrowState)(Object)arrow).ironsNouveau$session(null);if(motion!=null)motion.close();else arrow.discard();}
}
