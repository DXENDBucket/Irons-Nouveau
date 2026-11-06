package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.LivingEntity;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.worldflatter.WorldFlatter",remap=false)
public interface ApprenticeDrillAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
    @Invoker("getBreakSpeed") float ironsNouveau$speed(int level,LivingEntity caster);
    @Invoker("getEntityRange") double ironsNouveau$range(int level,LivingEntity caster);
    @Invoker("getPenetratedArmorAmplifier") int ironsNouveau$armor(int level,LivingEntity caster);
}
