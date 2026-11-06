package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MachineBinding;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tinylumberjack.TinyLumberjackSawEntity",remap=false)
public abstract class ApprenticeSawPoseMixin {
    @WrapOperation(method="moveToTarget",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getYRot()F",remap=true),remap=false)
    private float ironsNouveau$yaw(LivingEntity actor,Operation<Float> original) { var b=MachineBinding.current();return b==null?original.call(actor):b.yaw(); }
    @WrapOperation(method="moveToTarget",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getXRot()F",remap=true),remap=false)
    private float ironsNouveau$pitch(LivingEntity actor,Operation<Float> original) { var b=MachineBinding.current();return b==null?original.call(actor):b.pitch(); }
}
