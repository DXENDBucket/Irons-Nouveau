package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MistActors;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(LivingEntity.class)
public abstract class ApprenticeMistFluidMixin {
    @Inject(method="canStandOnFluid",at=@At("HEAD"),cancellable=true)
    private void ironsNouveau$fluid(FluidState fluid,CallbackInfoReturnable<Boolean> cir) {
        if(!fluid.isEmpty() && MistActors.canStand((LivingEntity)(Object)this))cir.setReturnValue(true);
    }
}
