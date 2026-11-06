package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.LivingEntity;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.compoundphial.CompoundPhial",remap=false)
public interface ApprenticePhialAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
    @Invoker("getSplashRadius") float ironsNouveau$radius(int level);
}
