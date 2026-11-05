package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.GunBinding;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.flyswatter.FlySwatterLauncherEntity",remap=false)
public abstract class ApprenticeFlyPitchMixin {
 @ModifyExpressionValue(method="tickOnServer",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getXRot()F"),remap=false)
 private float ironsNouveau$pitch(float nativePitch){var b=GunBinding.current();return b==null?nativePitch:b.pitch();}
}
