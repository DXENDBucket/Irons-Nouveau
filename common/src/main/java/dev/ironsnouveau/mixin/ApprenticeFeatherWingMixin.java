package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.featherrush.FeatherRushWingEntity",remap=false)
public abstract class ApprenticeFeatherWingMixin implements AnchoredWeaponState {
 @Unique private ExecutionAnchor ironsNouveau$anchor;
 public ExecutionAnchor ironsNouveau$anchor(){return ironsNouveau$anchor;}
 public void ironsNouveau$anchor(ExecutionAnchor value){ironsNouveau$anchor=value;}
 @Inject(method="tickOnServer",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$pose(ServerLevel world,CallbackInfo ci){if(ironsNouveau$anchor!=null){FeatherWingPose.place((Entity)(Object)this,ironsNouveau$anchor);ci.cancel();}}
}
