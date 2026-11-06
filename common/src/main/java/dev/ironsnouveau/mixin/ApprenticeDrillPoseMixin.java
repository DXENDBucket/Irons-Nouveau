package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MachineBinding;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.worldflatter.WorldFlatterDrillEntity",remap=false)
public abstract class ApprenticeDrillPoseMixin {
    @WrapOperation(method={"tickOnServer","handleCombatTarget"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getYRot()F",remap=true),remap=false)
    private float ironsNouveau$yaw(LivingEntity actor,Operation<Float> original) { var b=MachineBinding.current();return b==null?original.call(actor):b.yaw(); }
    @WrapOperation(method={"tickOnServer","handleCombatTarget"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getXRot()F",remap=true),remap=false)
    private float ironsNouveau$pitch(LivingEntity actor,Operation<Float> original) { var b=MachineBinding.current();return b==null?original.call(actor):b.pitch(); }
    @WrapOperation(method={"handleCombatTarget","getOwnerLookFallback"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getViewVector(F)Lnet/minecraft/world/phys/Vec3;",remap=true),remap=false)
    private Vec3 ironsNouveau$look(LivingEntity actor,float partial,Operation<Vec3> original) { var b=MachineBinding.current();return b==null?original.call(actor,partial):b.anchor.sample().direction(); }
}
