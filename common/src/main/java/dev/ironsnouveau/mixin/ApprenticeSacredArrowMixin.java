package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.arsconflux.api.projectile.ImpactTriggers;
import dev.ironsnouveau.casting.CastSession;
import dev.ironsnouveau.compat.apprentice.*;
import jp.aquafactory.apprenticecodex.spell.sacredarrow.SacredArrowEntity;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.sacredarrow.SacredArrowEntity",remap=false)
public abstract class ApprenticeSacredArrowMixin extends Projectile implements SacredArrowState {
 @Unique private CastSession ironsNouveau$session;@Unique private boolean ironsNouveau$driven;
 @Shadow private java.util.UUID targetId;
 protected ApprenticeSacredArrowMixin(EntityType<? extends Projectile> type,Level level){super(type,level);}
 public CastSession ironsNouveau$session(){return ironsNouveau$session;}public void ironsNouveau$session(CastSession value){ironsNouveau$session=value;}
 public boolean ironsNouveau$arsDriven(){return ironsNouveau$driven;}public void ironsNouveau$arsDriven(boolean value){ironsNouveau$driven=value;}
 public com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell confluxTrajectory(){return ironsNouveau$session!=null&&ironsNouveau$session.execution() instanceof SacredArrowExecution e?e.trajectory():null;}
 public void ironsNouveau$hit(HitResult hit){super.onHit(hit);}
 @WrapMethod(method={"tick","m_8119_"},remap=false)
 private void ironsNouveau$tick(Operation<Void> original){
  // Native client tick already renders the arrow and its stellar trail from synchronized movement.
  if(level().isClientSide||ironsNouveau$session==null){original.call();return;}
  if(ironsNouveau$driven){super.tick();return;}
  if(!ironsNouveau$session.activate(()->{original.call();return true;}))discard();
 }
 @WrapMethod(method="updateHoming",remap=false)
 private void ironsNouveau$speed(Operation<Void> original){original.call();if(ironsNouveau$session!=null&&targetId!=null)setDeltaMovement(getDeltaMovement().scale(ironsNouveau$session.plan().modifiers().speedMultiplier()));}
 @WrapMethod(method={"onHitEntity","m_5790_"},remap=false)
 private void ironsNouveau$entity(EntityHitResult hit,Operation<Void> original){
  var s=ironsNouveau$session;if(s==null){original.call(hit);return;}
  if(!s.permitted()||dev.arsconflux.api.targeting.Allies.areAllies(s.caster(),hit.getEntity()))return;
  if(ImpactTriggers.resolve(hit,ImpactTriggers.Policy.ENTITY_DAMAGE,()->original.call(hit)))s.impact(hit);
 }
 @WrapMethod(method={"onHitBlock","m_8060_"},remap=false)
 private void ironsNouveau$block(BlockHitResult hit,Operation<Void> original){
  boolean physical=!((SacredArrowEntity)(Object)this).isChasing();original.call(hit);
  if(physical&&ironsNouveau$session!=null)ironsNouveau$session.impact(hit);
 }
}
