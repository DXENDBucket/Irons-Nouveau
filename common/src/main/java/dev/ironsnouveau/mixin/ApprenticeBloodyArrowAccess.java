package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.bloodyarrow.BloodyArrow", remap=false)
public interface ApprenticeBloodyArrowAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level, LivingEntity caster);
    @Invoker("getOrbCount") int ironsNouveau$orbs(int level);
    @Invoker("getOrbHealing") float ironsNouveau$healing(int level, LivingEntity caster);
}
