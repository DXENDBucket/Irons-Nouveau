package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.linearbuild.LinearBuild",remap=false)
public interface ApprenticeLinearAccess {
 @Invoker("getAdditionalPlaceManaCost") int ironsNouveau$cost(LivingEntity player);
 @Invoker("isWithinAxisRange") boolean ironsNouveau$range(LivingEntity player,BlockPos pos);
}
