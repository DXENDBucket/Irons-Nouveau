package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.AnchoredWeaponState;
import dev.arsconflux.api.execution.ExecutionAnchor;
import jp.aquafactory.apprenticecodex.spell.thermalprocess.ThermalProcessThrowerEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.thermalprocess.ThermalProcessThrowerEntity",remap=false)
public abstract class ApprenticeThermalEmitterMixin implements AnchoredWeaponState, dev.ironsnouveau.compat.apprentice.FireEmitterControl {
 @Unique private ExecutionAnchor ironsNouveau$anchor;
 @Shadow @Final private static EntityDataAccessor<Boolean> IS_ATTACKING;
 public ExecutionAnchor ironsNouveau$anchor(){return ironsNouveau$anchor;}
 public void ironsNouveau$anchor(ExecutionAnchor value){ironsNouveau$anchor=value;}
 @Invoker("fireBeam") public abstract void ironsNouveau$emit(ServerLevel world,LivingEntity caster,Vec3 aim);
 public void ironsNouveau$attacking(){((ThermalProcessThrowerEntity)(Object)this).getEntityData().set(IS_ATTACKING,true);}
 @Inject(method="tickOnServer",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$managed(ServerLevel world,CallbackInfo ci){if(ironsNouveau$anchor!=null)ci.cancel();}
}
