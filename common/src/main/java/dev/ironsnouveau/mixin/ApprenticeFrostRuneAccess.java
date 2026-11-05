package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.frostrune.FrostRune",remap=false)
public interface ApprenticeFrostRuneAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level, LivingEntity caster);
    @Invoker("getSurviveTick") int ironsNouveau$duration(int level, LivingEntity caster);
}
