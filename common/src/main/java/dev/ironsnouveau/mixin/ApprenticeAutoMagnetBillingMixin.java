package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.AutoMagnetBilling;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.automagnet.AutoMagnetFamiliarEntity", remap = false)
public abstract class ApprenticeAutoMagnetBillingMixin implements AutoMagnetBilling.Access {
    @Shadow private double collectMana;
    @Unique private final AutoMagnetBilling ironsNouveau$account = new AutoMagnetBilling();
    public AutoMagnetBilling ironsNouveau$billing() { return ironsNouveau$account; }

    @WrapMethod(method = "tryConsumeCollectMana")
    private boolean ironsNouveau$collect(LivingEntity owner, Operation<Boolean> original) {
        return AutoMagnetBilling.managed(owner) ? ironsNouveau$account.pay(owner, collectMana) : original.call(owner);
    }
}
