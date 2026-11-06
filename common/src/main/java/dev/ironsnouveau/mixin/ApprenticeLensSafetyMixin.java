package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.LensScope;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLensTargetSafety",remap=false)
public abstract class ApprenticeLensSafetyMixin {
    @WrapOperation(method="validate",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;",remap=true),remap=false)
    private static HitResult ironsNouveau$arsHit(LivingEntity viewer,double distance,float partial,boolean fluids,Operation<HitResult> original) {
        var hit=viewer instanceof ServerPlayer player?LensScope.pick(player):null;
        return hit==null?original.call(viewer,distance,partial,fluids):hit;
    }
}
