package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.healingbloom.HealingBloomPlacementHelper$PlacementResult",remap=false)
public interface ApprenticeBloomPlacementResult {
 @Accessor("blockPos") BlockPos ironsNouveau$block();
 @Accessor("center") Vec3 ironsNouveau$center();
 @Accessor("placementBox") AABB ironsNouveau$box();
}
