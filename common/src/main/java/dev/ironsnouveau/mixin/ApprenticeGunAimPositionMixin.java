package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.GunBinding;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.commencefire.CommenceFireRifleEntity","jp.aquafactory.apprenticecodex.spell.flyswatter.FlySwatterLauncherEntity"},remap=false)
public abstract class ApprenticeGunAimPositionMixin {
 @Inject(method="getAimingPosition",at=@At("HEAD"),cancellable=true,remap=false)
 private static void ironsNouveau$aim(LivingEntity owner,CallbackInfoReturnable<Vec3> cir){var b=GunBinding.current();if(b!=null)cir.setReturnValue(b.standby());}
}
