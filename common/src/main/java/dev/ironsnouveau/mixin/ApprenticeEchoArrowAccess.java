package dev.ironsnouveau.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.echoarrow.EchoArrow", remap = false)
public interface ApprenticeEchoArrowAccess {
    @Invoker("getDamage") float ironsNouveau$damage();
    @Invoker("getArrowCount") int ironsNouveau$count(int level, LivingEntity caster);
}
