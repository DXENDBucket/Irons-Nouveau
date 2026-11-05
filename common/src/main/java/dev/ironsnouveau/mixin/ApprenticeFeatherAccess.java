package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.featherrush.FeatherRush",remap=false)
public interface ApprenticeFeatherAccess {
 @Invoker("getTargetRpm") int ironsNouveau$rpm(int level,LivingEntity caster);
 @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
}
