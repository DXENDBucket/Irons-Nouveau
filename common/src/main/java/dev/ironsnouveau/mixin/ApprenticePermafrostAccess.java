package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.totemofpermafrost.TotemOfPermafrost",remap=false)
public interface ApprenticePermafrostAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level, LivingEntity caster);
    @Invoker("getSlownessAmplifier") int ironsNouveau$slow(int level, LivingEntity caster);
}
