package dev.ironsnouveau.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.remoteeye.RemoteEye", remap = false)
public interface ApprenticeRemoteEyeAccess {
    @Invoker("getDuration") int ironsNouveau$duration(int level, LivingEntity caster);
}
