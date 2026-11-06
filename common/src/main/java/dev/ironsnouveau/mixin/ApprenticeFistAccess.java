package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.heavenlyfist.HeavenlyFist",remap=false)
public interface ApprenticeFistAccess {
 @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
 @Invoker("getRadius") float ironsNouveau$radius(int level,LivingEntity caster);
 @Invoker("getPressProcessCapacity") int ironsNouveau$capacity(int level,LivingEntity caster);
}
