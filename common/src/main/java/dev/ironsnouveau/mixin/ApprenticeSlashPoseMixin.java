package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.slashblade.SlashBladeKatanaEntity",remap=false)
public abstract class ApprenticeSlashPoseMixin implements AnchoredWeaponState {
 @Unique private ExecutionAnchor ironsNouveau$anchor;
 public ExecutionAnchor ironsNouveau$anchor(){return ironsNouveau$anchor;}
 public void ironsNouveau$anchor(ExecutionAnchor value){ironsNouveau$anchor=value;}
 @Inject(method="refreshAttackPose",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$pose(LivingEntity owner,CallbackInfo ci){if(ironsNouveau$anchor!=null){EvocationBladePose.place((Entity)(Object)this,ironsNouveau$anchor,false);ci.cancel();}}
}
