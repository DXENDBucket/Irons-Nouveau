package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.LivingEntity;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.extract.Extract",remap=false)
public interface ApprenticeExtractAccess {
    @Invoker("getAmplify") int ironsNouveau$amplifier(int level,LivingEntity caster);
}
