package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ironsnouveau.compat.apprentice.CelestialOrigin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.illuminatestellar.IlluminateStellarStarEntity",remap=false)
public abstract class ApprenticeStellarFacingMixin {
    @ModifyExpressionValue(method="pickLaunchTarget",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;"),remap=false)
    private Vec3 ironsNouveau$look(Vec3 original){return CelestialOrigin.pose((Entity)(Object)this,true,original);}
    @ModifyExpressionValue(method="pickLaunchTarget",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getEyePosition()Lnet/minecraft/world/phys/Vec3;"),remap=false)
    private Vec3 ironsNouveau$eyes(Vec3 original){return CelestialOrigin.pose((Entity)(Object)this,false,original);}
}
