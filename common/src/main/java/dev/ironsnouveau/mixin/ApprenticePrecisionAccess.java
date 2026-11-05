package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.precisionjack.PrecisionJack",remap=false)
public interface ApprenticePrecisionAccess {
 @Invoker("getDamage") float ironsNouveau$damage();
 @Invoker("getLootingBonus") int ironsNouveau$looting(int level,LivingEntity caster);
 @Invoker("getDuplicateDropChancePercent") int ironsNouveau$duplicate(int level,LivingEntity caster);
}
