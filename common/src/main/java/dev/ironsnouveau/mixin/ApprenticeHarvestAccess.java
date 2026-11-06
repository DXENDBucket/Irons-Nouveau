package dev.ironsnouveau.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.harvestmoon.HarvestMoon", remap=false)
public interface ApprenticeHarvestAccess {
    @Invoker("getRange") double ironsNouveau$range(int level, LivingEntity caster);
}
