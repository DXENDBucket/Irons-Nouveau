package dev.ironsnouveau.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.treasuredivination.TreasureDivination", remap=false)
public interface ApprenticeTreasureAccess {
    @Invoker("applyCastingMobility") void ironsNouveau$mobility(LivingEntity caster);
}
