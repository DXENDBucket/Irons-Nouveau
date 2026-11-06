package dev.ironsnouveau.mixin;

import java.util.List;
import net.minecraft.core.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.earthforge.EarthForge", remap=false)
public interface ApprenticeEarthAccess {
    @Invoker("getRange") double ironsNouveau$range(int level, LivingEntity caster);
    @Invoker("getRadius") int ironsNouveau$radius(int level, LivingEntity caster);
    @Invoker("resolveCenterPos") BlockPos ironsNouveau$center(Level world, BlockPos hit, Direction face);
    @Invoker("collectPlaceablePositions") List<BlockPos> ironsNouveau$positions(Level world, BlockPos center, Direction face, int radius);
}
