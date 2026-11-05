package dev.ironsnouveau.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "jp.aquafactory.apprenticecodex.spell.divinepossession.DivinePossession", remap = false)
public interface ApprenticeDivineAccess {
    @Invoker("getDurationTicks")
    int ironsNouveau$duration(int rank, LivingEntity caster);
}
