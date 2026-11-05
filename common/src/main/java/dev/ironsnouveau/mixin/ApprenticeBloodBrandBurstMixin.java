package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.BloodBrandBinding;
import jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrandState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrandBurst", remap=false)
public abstract class ApprenticeBloodBrandBurstMixin {
    @WrapMethod(method="burst")
    private static void ironsNouveau$burst(ServerLevel world, LivingEntity origin, LivingEntity caster,
            BloodBrandState state, boolean enhanced, Operation<Void> original) {
        BloodBrandBinding.burst((BloodBrandBinding.State)(Object)state, caster,
                () -> original.call(world, origin, caster, state, enhanced));
    }
}
