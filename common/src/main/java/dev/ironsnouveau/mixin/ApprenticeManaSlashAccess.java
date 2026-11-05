package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.manaslash.ManaSlash",remap=false)
public interface ApprenticeManaSlashAccess {
 @Invoker("resolveCatalystStack") java.util.Optional<ItemStack> ironsNouveau$catalyst(LivingEntity caster);
 @Invoker("getDamage") float ironsNouveau$damage(int rank,LivingEntity caster,ItemStack stack);
 @Invoker("getDamageMultiplier") float ironsNouveau$multiplier();
}
