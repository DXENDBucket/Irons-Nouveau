package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.gracedrain.GracedRain",remap=false)
public interface ApprenticeRainAccess {
 @Invoker("getHealAmount") float ironsNouveau$heal(int level,LivingEntity caster);
 @Invoker("getEffectRadiusBlocks") int ironsNouveau$radius(int level,LivingEntity caster);
 @Invoker("getGrowthIntervalTicks") int ironsNouveau$growth(int level,LivingEntity caster);
}
