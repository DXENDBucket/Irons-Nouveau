package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.GunBinding;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.dualacrobat.DualAcrobatSmgEntity",remap=false)
public abstract class ApprenticeDualCenterMixin {
 @Inject(method="calculateCenterPosition",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$center(LivingEntity owner,CallbackInfoReturnable<Vec3> cir){var b=GunBinding.current();if(b!=null)cir.setReturnValue(b.standby());}
}
