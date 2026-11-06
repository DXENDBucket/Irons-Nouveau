package dev.ironsnouveau.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.moonlight.MoonLight", remap = false)
public interface ApprenticeMoonLightAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level, LivingEntity caster);
    @Invoker("getDistance") double ironsNouveau$distance(int level);
}
