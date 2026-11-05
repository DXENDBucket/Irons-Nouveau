package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.GunBinding;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
/** Native assisted aim has its own geometry rather than delegating to RaycastTools. */
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.utility.SummonedFirearmTools",remap=false)
public abstract class ApprenticeAssistedAimMixin {
 @WrapOperation(method="resolveAssistedAim",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getViewVector(F)Lnet/minecraft/world/phys/Vec3;",remap=true),remap=false)
 private static Vec3 ironsNouveau$direction(LivingEntity caster,float partial,Operation<Vec3> original){var t=dev.ironsnouveau.compat.apprentice.TiroScope.current();if(t!=null)return t.direction();var b=GunBinding.current();return b==null?original.call(caster,partial):b.anchor.sample().direction();}
 @WrapOperation(method="resolveAssistedAim",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;",remap=true),remap=false)
 private static Vec3 ironsNouveau$origin(LivingEntity caster,float partial,Operation<Vec3> original){var t=dev.ironsnouveau.compat.apprentice.TiroScope.current();if(t!=null)return t.origin();var b=GunBinding.current();return b==null?original.call(caster,partial):b.anchor.sample().origin();}
 @WrapOperation(method="resolveAssistedAim",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getBoundingBox()Lnet/minecraft/world/phys/AABB;",remap=true),remap=false)
 private static AABB ironsNouveau$bounds(LivingEntity caster,Operation<AABB> original){var b=GunBinding.current();var box=original.call(caster);var t=dev.ironsnouveau.compat.apprentice.TiroScope.current();if(t!=null)return box.move(t.origin().subtract(caster.getEyePosition()));return b==null?box:box.move(b.anchor.sample().origin().subtract(caster.getEyePosition()));}
}
