package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ironsnouveau.compat.apprentice.ApprenticeChannelScope;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.lockonray.LockOnRay",remap=false)
public abstract class ApprenticeLockRayOriginMixin {
 @ModifyExpressionValue(method="onServerCastTick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getEyePosition()Lnet/minecraft/world/phys/Vec3;"),remap=false)
 private Vec3 ironsNouveau$eyes(Vec3 original){var f=ApprenticeChannelScope.current();return f!=null&&f.ray()?f.eyes():original;}
}
