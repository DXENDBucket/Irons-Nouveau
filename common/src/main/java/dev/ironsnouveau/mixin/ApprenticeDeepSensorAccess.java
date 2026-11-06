package dev.ironsnouveau.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.deepsensor.DeepSensor", remap = false)
public interface ApprenticeDeepSensorAccess {
    @Invoker("getDuration") int ironsNouveau$duration(int level, LivingEntity caster);
}
