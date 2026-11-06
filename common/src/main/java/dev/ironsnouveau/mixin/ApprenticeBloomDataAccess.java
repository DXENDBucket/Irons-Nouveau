package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.core.BlockPos;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.healingbloom.HealingBloom$HealingBloomCastData",remap=false)
public interface ApprenticeBloomDataAccess {
 @Accessor("position") void ironsNouveau$position(BlockPos position);
}
