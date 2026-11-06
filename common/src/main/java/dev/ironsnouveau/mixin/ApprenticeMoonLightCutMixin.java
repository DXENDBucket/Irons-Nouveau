package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.CelestialOrigin;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.moonlight.MoonLightChargeCutEntity", remap = false)
public abstract class ApprenticeMoonLightCutMixin {
    @WrapMethod(method = {"tick", "m_8119_"}, remap = false)
    private void ironsNouveau$tick(Operation<Void> original) {
        var entity = (Entity) (Object) this;
        if (entity.level().isClientSide) { original.call(); return; }
        CelestialOrigin.run(entity, () -> original.call());
    }
}
