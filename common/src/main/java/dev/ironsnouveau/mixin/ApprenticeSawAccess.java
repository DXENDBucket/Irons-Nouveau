package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.LivingEntity;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tinylumberjack.TinyLumberjack",remap=false)
public interface ApprenticeSawAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
    @Invoker("getBreakSpeed") float ironsNouveau$speed(int level,LivingEntity caster);
    @Invoker("getReachSpeed") int ironsNouveau$reach();
}
