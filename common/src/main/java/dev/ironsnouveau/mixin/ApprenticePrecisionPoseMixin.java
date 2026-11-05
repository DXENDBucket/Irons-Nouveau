package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.phys.Vec3;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.precisionjack.PrecisionJackKnifeEntity",remap=false)
public abstract class ApprenticePrecisionPoseMixin implements AnchoredWeaponState {
 @Unique private ExecutionAnchor ironsNouveau$anchor;
 public ExecutionAnchor ironsNouveau$anchor(){return ironsNouveau$anchor;}
 public void ironsNouveau$anchor(ExecutionAnchor value){ironsNouveau$anchor=value;}
 @WrapMethod(method="tickOnServer",remap=false)
 private void ironsNouveau$pose(ServerLevel world,Operation<Void> original){original.call(world);if(ironsNouveau$anchor!=null)EvocationBladePose.place((Entity)(Object)this,ironsNouveau$anchor,true);}
 @Inject(method="getStandbyPosition",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$position(CallbackInfoReturnable<Vec3> cir){if(ironsNouveau$anchor!=null){var p=ironsNouveau$anchor.sample().origin();cir.setReturnValue(ironsNouveau$anchor.entity()==null?p:p.add(0,-.75,0));}}
}
