package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.LivingEntity;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.sacredarrow.SacredArrow",remap=false)
public interface ApprenticeSacredArrowAccess {
 @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
 @Invoker("getPenetrateDamageMultiplier") float ironsNouveau$penetration();
}
